import com.powers.magic.*;
import java.util.Comparator;
import java.util.TreeSet;

/**
 * Exercise both caller orders in the packaged resolver. Run on Java 25 with
 * java -cp "powers-1.0.7.jar:$MINECRAFT_RUNTIME_CLASSPATH" scripts/OrderedInteractions.java > ordered.csv
 * This checks arithmetic and ordering. World effects need separate observations.
 */
class OrderedInteractions {
    public static void main(String[] args) {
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
                for (int left : new int[]{0, 1, 10, 100}) for (int right : new int[]{0, 1, 10, 100}) {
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
