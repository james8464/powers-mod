import { test } from "node:test"
import assert from "node:assert/strict"
import { readFileSync } from "node:fs"
import { runInNewContext } from "node:vm"

const page = readFileSync(new URL("../docs/interactions/reference.html", import.meta.url), "utf8")
const data = JSON.parse(
  page.match(/<script id="catalogue" type="application\/json">([\s\S]+?)<\/script>/)[1],
)
const lookup = page.match(/<script id="lookup">([\s\S]+?)<\/script>/)[1]
const { interaction, filtered } = runInNewContext(lookup + "\n;({interaction,filtered})")
const index = (id) => data.actions.findIndex((action) => action.id === id)

test("each catalogue pair resolves in both directions, including self-pairs", () => {
  assert.equal(data.actions.length, 64)
  let count = 0
  for (let i = 0; i < data.actions.length; i++) {
    for (let j = i; j < data.actions.length; j++) {
      const forward = interaction(data, i, j)
      const reverse = interaction(data, j, i)
      assert.ok(forward.rule.mechanics)
      assert.equal(forward.rule, reverse.rule)
      assert.deepEqual(forward.sides[0], reverse.sides[1])
      assert.deepEqual(forward.sides[1], reverse.sides[0])
      for (const side of forward.sides) {
        assert.ok([side.potency, side.duration, side.range].every(Number.isFinite))
      }
      count++
    }
  }
  assert.equal(count, 2080)
})

test("an asymmetric block stays attached to the right action after a swap", () => {
  const result = interaction(data, index("astral_projection"), index("amethyst_block"))
  assert.equal(result.rule.outcome, "CANCEL")
  assert.equal(result.sides[0].blocked, true)
  assert.equal(result.sides[1].blocked, false)
  assert.equal(result.sides[0].potency, 0)
  assert.equal(result.sides[1].potency, 1)
})
test("filtering joins search terms, origin and outcome", () => {
  const start = index("energy_beam")
  const matches = filtered(data, start, "ICE steam", "INNATE", "TRANSFORM")
  assert.equal(matches.length, 1)
  assert.equal(matches[0].action.id, "ice_manipulation")
  assert.equal(matches[0].rule.replacement_aspect, "MOTION")
  assert.equal(filtered(data, start, "ice manipulation", "SPELL", "").length, 0)
  assert.equal(filtered(data, start, "", "INNATE", "").length, 23)
  assert.equal(filtered(data, start, "", "", "").length, 64)
  assert.equal(filtered(data, start, "unknown action", "", "").length, 0)
})
