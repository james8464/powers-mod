import com.powers.magic.*;
import java.util.Comparator;
import java.util.TreeSet;

/**
 * Exercise both caller orders in the packaged resolver. Run on Java 25 with
 * java -cp "powers-1.0.9.jar:$MINECRAFT_RUNTIME_CLASSPATH" scripts/OrderedInteractions.java > ordered.csv
 * This checks arithmetic and ordering. World effects need separate observations.
 */
class OrderedInteractions {
    public static void main(String[] args) throws java.io.IOException {
        if (args.length == 1) {
            System.setOut(new java.io.PrintStream(args[0], java.nio.charset.StandardCharsets.UTF_8));
        }
        var catalogue = MagicActionCatalogue.defaults();
        var resolver = MagicInteractionResolver.defaults(catalogue);
        var actions = catalogue.definitions().stream()
                .sorted(Comparator.comparing(MagicActionDefinition::id)).toList();
        int pairs = 0;
        System.out.println("first,second,first_origin,second_origin,neutral,motif,context_outcomes,verified_resolver_contexts,live_pair_coverage");
        for (var a : actions) for (var b : actions) {
            var base = resolver.resolve(a, b, InteractionContext.DEFAULT);
            var outcomes = new TreeSet<String>();
            int checks = 0;
            for (int flags = 0; flags < 8; flags++) {
                boolean wet = (flags & 1) != 0;
                boolean grounded = (flags & 2) != 0;
                boolean protectedArea = (flags & 4) != 0;
                // The resolver compares the difference of the two rank bonuses.
                // Check every attainable difference, including both sides of each eclipse threshold.
                for (int delta = -100; delta <= 100; delta++) {
                    int left = Math.max(delta, 0);
                    int right = Math.max(-delta, 0);
                    var context = new InteractionContext(wet, grounded, protectedArea, left, right);
                    var forward = resolver.resolve(a, b, context);
                    var reverse = resolver.resolve(b, a, new InteractionContext(wet, grounded, protectedArea, right, left));
                    if (!forward.hasFiniteMultipliers() || !forward.cue().isComplete()
                            || !forward.equals(resolver.resolve(a, b, context))
                            || forward.outcome() != reverse.outcome()
                            || forward.replacementAspect() != reverse.replacementAspect()
                            || !forward.cue().motif().equals(reverse.cue().motif())
                            || forward.blocksFirst() != reverse.blocksSecond()
                            || forward.firstPotencyMultiplier() != reverse.secondPotencyMultiplier()
                            || forward.firstRangeMultiplier() != reverse.secondRangeMultiplier()
                            || forward.firstDurationMultiplier() != reverse.secondDurationMultiplier()) {
                        throw new AssertionError(a.id() + " / " + b.id() + " at " + context);
                    }
                    if (Math.abs(delta) <= 98 && !forward.equals(resolver.resolve(a, b,
                            new InteractionContext(wet, grounded, protectedArea, left + 2, right + 2)))) {
                        throw new AssertionError("Equal rank increases changed " + a.id() + " / " + b.id());
                    }
                    outcomes.add(forward.outcome().name());
                    checks++;
                }
            }
            System.out.println(a.id().value() + "," + b.id().value() + "," + a.origin() + "," + b.origin()
                    + "," + base.outcome() + "," + base.cue().motif() + "," + String.join("|", outcomes)
                    + "," + checks + ",Outstanding");
            pairs++;
        }
        System.err.println(pairs + " ordered action pairs");
    }
}
