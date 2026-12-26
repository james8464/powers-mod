package com.powers.knowledge;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Deterministic token/phrase index for curated offline knowledge entries. */
public final class KnowledgeIndex implements KnowledgeProvider {
	private static final Set<String> FILLER = Set.of("the", "and", "with", "how", "that", "from", "one",
			"could", "would", "can", "for", "what", "which", "who", "your", "you", "are", "have");
	private static final Pattern DEFINITION = Pattern.compile(
			"^(?:what (?:is|does)|how (?:does|do i (?:use|cast))|tell me about|explain) (?:the |a |an )?(.+?)(?: work| do)?$");

	private record Indexed(KnowledgeEntry entry, String title, List<String> keywords, Set<String> tokens) {
		static Indexed of(KnowledgeEntry entry) {
			String title = normalize(entry.title());
			List<String> keywords = entry.keywords().stream().map(KnowledgeIndex::normalize).toList();
			Set<String> terms = KnowledgeIndex.tokens(title);
			for (String keyword : keywords) terms.addAll(KnowledgeIndex.tokens(keyword));
			return new Indexed(entry, title, keywords, Set.copyOf(terms));
		}
	}

	private final List<Indexed> indexed;
	private final Map<String, KnowledgeEntry> actions;

	private final List<KnowledgeEntry> entries;

	public KnowledgeIndex(List<KnowledgeEntry> entries) {
		this.entries = entries == null ? List.of() : List.copyOf(entries);
		indexed = this.entries.stream().map(Indexed::of).toList();
		Map<String, KnowledgeEntry> names = new HashMap<>();
		for (Indexed term : indexed) {
			if (!term.entry.id().contains("generated/actions/")) continue;
			names.put(term.title, term.entry);
			names.put(term.title.replace(' ', '_'), term.entry);
		}
		actions = Map.copyOf(names);
	}

	String definition(String question, int rank) {
		String key = normalize(question);
		var match = DEFINITION.matcher(key);
		KnowledgeEntry entry = actions.get(match.matches() ? match.group(1) : key);
		return entry == null || entry.revealRank() > rank ? "" : entry.answer();
	}

	public KnowledgeAnswer answer(String question, int revealRank) {
		return answer(new KnowledgeQuery(question, revealRank, List.of()));
	}

	@Override
	public KnowledgeAnswer answer(KnowledgeQuery query) {
		String normalized = normalize(query.question());
		Set<String> tokens = tokens(normalized);
		KnowledgeEntry visible = null;
		int best = 0;
		boolean withheld = false;
		for (Indexed candidate : indexed) {
			int value = score(candidate, normalized, tokens);
			if (value <= 0) continue;
			if (query.revealRank() < candidate.entry.revealRank()) {
				withheld |= value >= 3;
				continue;
			}
			if (value > best || value == best && candidate.entry.id().compareTo(visible.id()) < 0) {
				visible = candidate.entry;
				best = value;
			}
		}
		if (visible == null) {
			String answer = withheld
					? "I recognise that truth, but your rank cannot yet bear it."
					: "I cannot verify that from loaded registries, recipes, or authored lore."
						+ " I will not invent an answer.";
			return new KnowledgeAnswer("", answer, 0.0, List.of("offline knowledge index"),
					query.contextRegistryIds());
		}
		double confidence = Math.min(1.0, best / 8.0);
		return new KnowledgeAnswer(visible.id(), visible.answer(), confidence,
				visible.sources(), query.contextRegistryIds());
	}

	public List<KnowledgeEntry> entries() {
		return entries;
	}

	private static int score(Indexed term, String question, Set<String> queryTokens) {
		int score = phrase(question, term.title) ? 6 : 0;
		for (String keyword : term.keywords) {
			if (phrase(question, keyword)) score += 4;
		}
		for (String token : queryTokens) if (term.tokens.contains(token)) score++;
		return score;
	}

	private static boolean phrase(String text, String key) {
		if (key.isBlank() || FILLER.contains(key)) return false;
		for (int i = text.indexOf(key); i >= 0; i = text.indexOf(key, i + 1)) {
			int end = i + key.length();
			if ((i == 0 || text.charAt(i - 1) == ' ') && (end == text.length() || text.charAt(end) == ' ')) return true;
		}
		return false;
	}

	private static Set<String> tokens(String value) {
		Set<String> result = new LinkedHashSet<>();
		for (String token : value.split(" ")) {
			if (token.length() >= 3 && !FILLER.contains(token)) result.add(token);
		}
		return result;
	}

	private static String normalize(String value) {
		return value == null ? "" : value.toLowerCase(Locale.ROOT)
				.replaceAll("[^a-z0-9_:]+", " ").strip().replaceAll(" +", " ");
	}
}
