package com.powers.shadow;

/** Exercises the standalone filter without loading any native libraries. */
public final class ReplyCheck {
	private ReplyCheck() {}

	public static void main(String[] args) {
		String question = "I named my blade Ashwake. What item is in my off hand?";
		String prompt = "<|im_start|>user\n" + question + "<|im_end|>\n"
				+ "<|im_start|>assistant\nA torch.<|im_end|>\n";
		for (String invalid : new String[]{question, "A torch.", "[Observation: torch]", "/stop", " ", "user: hello"}) {
			if (ShadowWorker.usable(prompt, invalid)) throw new AssertionError(invalid);
		}
		if (!ShadowWorker.usable(prompt, "You named it Ashwake.")) throw new AssertionError("Valid reply lost");
	}
}
