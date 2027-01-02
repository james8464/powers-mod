#!/usr/bin/env python3

import importlib.util
import subprocess
import tempfile
import unittest
from pathlib import Path
from unittest import mock


ROOT = Path(__file__).resolve().parents[2]
SPEC = importlib.util.spec_from_file_location(
    "run_deterministic_gametests", ROOT / "scripts/run_deterministic_gametests.py")
RUNNER = importlib.util.module_from_spec(SPEC)
assert SPEC.loader is not None
SPEC.loader.exec_module(RUNNER)


class DeterministicGameTestRunnerTest(unittest.TestCase):
    def test_discovers_sorted_server_gametests_and_ignores_client_sources(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            server = root / "src/gametest/java/com/example/AlphaGameTests.java"
            client = root / "src/gametest/java/com/example/ClientGameTests.java"
            server.parent.mkdir(parents=True)
            server.write_text("""
                package com.example;
                import net.fabricmc.fabric.api.gametest.v1.GameTest;
                public final class AlphaGameTests {
                    @GameTest public void zebraCase() {}
                    @GameTest public void alphaCase() {}
                }
                """, encoding="utf-8")
            manifest = root / "src/gametest/resources/fabric.mod.json"
            manifest.parent.mkdir(parents=True)
            manifest.write_text("""
                {"entrypoints": {"fabric-gametest": [
                  "com.example.AlphaGameTests"
                ], "fabric-client-gametest": []}}
                """, encoding="utf-8")
            client.write_text("""
                import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
                public final class ClientGameTests implements FabricClientGameTest {}
                """, encoding="utf-8")

            self.assertEqual([
				"minecraft:always_pass",
                "powers-gametest:alpha_game_tests_alpha_case",
                "powers-gametest:alpha_game_tests_zebra_case",
            ], RUNNER.discover_test_ids(root))

    def test_repository_inventory_matches_the_registered_server_tests(self):
        # Include the vanilla bootstrap test in the registered inventory.
        registered = RUNNER.discover_test_ids(ROOT)
        self.assertEqual(776, len(registered))
        self.assertIn("powers-gametest:union_watch_game_tests_first_hour_crossing_keeps_both_packs_and_only_closes_for_the_traveller", registered)
        self.assertIn("powers-gametest:borrowed_seconds_game_tests_first_hour_halves_only_the_lenders_spring", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_green_council_shares_the_keeper_gift_but_only_the_caller_holds_the_tide", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_forge_blade_breaks_only_the_crystal_backed_channel", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_staff_trades_vessel_damage_for_personal_cover", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_last_mantle_spends_one_fuse_and_guards_willing_allies", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_white_scar_lures_one_echo_and_rewards_only_the_bearer", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_temple_plates_require_all_seven_and_return_the_crystal_in_hand", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_sky_vault_carries_time_only_to_willing_callers", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_vacant_chair_prioritises_wounds_without_breaking_consent", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_heart_forge_retains_the_suit_and_spends_six_charges", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_quiet_ward_needs_false_pulse_then_purges_only_decay_and_poison", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_tower_pursuit_needs_the_lift_and_cover_then_repels_once", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_repaired_mill_shares_the_last_fuse_with_the_core", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_fourth_signal_requires_diversion_and_lift_per_player", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_fetter_exchange_charges_once_and_leaves_an_exit", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_silent_walk_checks_the_gate_then_veils_awilling_partner", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_rose_exchange_shares_twelve_shots_and_keeps_player_arrows", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_mire_needs_power_and_compass_but_return_is_free", registered)
        self.assertIn("powers-gametest:signal_recovery_game_tests_dust_holds_the_watch_signal_past_the_ordinary_window", registered)
        self.assertIn("powers-gametest:signal_recovery_game_tests_red_sun_separates_clearance_and_restarts_one_empty_device", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_buried_lift_checks_its_landing_and_returns_to_the_lodge", registered)
        self.assertIn("powers-gametest:signal_recovery_game_tests_four_watches_require_distinct_posts_and_rescue_consent", registered)
        self.assertIn("powers-gametest:signal_recovery_game_tests_first_passage_requires_both_seals_and_returns_the_group", registered)
        self.assertIn("powers-gametest:signal_recovery_game_tests_signal_school_meadow_relays_light_in_order_and_reset", registered)
        self.assertIn("powers-gametest:signal_recovery_game_tests_consent_and_both_inventories_matter_before_any_dust_is_spent", registered)
        self.assertIn("powers-gametest:union_people_game_tests_a_stall_can_have_both_aseller_and_acustomer", registered)
        self.assertIn("powers-gametest:blackcap_game_tests_vanished_clock_requires_the_wick_and_has_afree_exit", registered)
        self.assertIn("powers-gametest:blackcap_game_tests_vanished_street_keeps_both_readers_and_both_returns_separate", registered)
        self.assertIn("powers-gametest:borrowed_seconds_game_tests_the_dials_five_extra_seconds_belong_to_the_lender", registered)
        self.assertIn("powers-gametest:union_seal_game_tests_vanished_street_rewards_the_candle_bearer_with_an_earlier_escape", registered)
        self.assertIn("powers-gametest:union_volunteers_game_tests_one_watch_two_readers", registered)
        self.assertIn("powers-gametest:union_seal_game_tests_seal_blocks_escape_but_not_recovery", registered)
        self.assertIn("powers-gametest:union_seal_game_tests_seal_requires_an_unobstructed_hostile_target", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_only_the_reader_can_finish_the_fifth_note", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_open_cell_suppresses_magic_without_trapping_the_watch", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_poppy_crossing_checks_both_hands_and_the_return_stone", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_pressure_plate_in_the_signal_school_releases_the_wider_ward", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_strangers_opt_in_and_the_bell_does_not_override_an_existing_ward", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_the_bell_speaks_only_for_the_reader_on_the_tower", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_the_letter_shares_the_clock_without_stealing_the_other_journeys", registered)
        self.assertIn("powers-gametest:union_watch_game_tests_the_lower_patrol_works_even_when_someone_already_threw_the_switch", registered)
        self.assertIn("powers-gametest:last_retreat_game_tests_the_iron_road_tests_both_hands_and_the_rescue", registered)
        self.assertIn("powers-gametest:last_retreat_game_tests_two_sides_of_the_verdict_belong_to_one_reader", registered)
        self.assertIn("powers-gametest:shadow_diversion_game_tests_a_specific_order_leaves_the_closer_skeleton_alone", registered)
        self.assertIn("powers-gametest:shadow_diversion_game_tests_diverts_only_current_visible_attackers", registered)
        self.assertIn("powers-gametest:shadow_diversion_game_tests_hidden_suppressed_and_blocked_cannot_draw_or_pay", registered)
        self.assertIn("powers-gametest:meridian_game_tests_a_feather_catches_one_fall_without_spending_the_remaining_seconds", registered)
        self.assertIn("powers-gametest:meridian_game_tests_a_feather_takes_the_other_branch_of_the_pendulum", registered)
        self.assertIn("powers-gametest:meridian_game_tests_a_gifted_landing_needs_consent_and_can_be_smothered", registered)
        self.assertIn("powers-gametest:meridian_game_tests_a_missed_bell_does_not_erase_an_earlier_ringer_or_spoil_their_friend", registered)
        self.assertIn("powers-gametest:hidden_supper_game_tests_one_timed_rescue_shares_one_loaf_and_does_not_teach_the_patient", registered)
        self.assertIn("powers-gametest:hidden_supper_game_tests_winding_the_clock_requires_an_intact_pendulum_and_two_empty_hands_lead_home", registered)
        self.assertIn("powers-gametest:kingdom_passage_game_tests_buried_hub_sends_eight_pilots_through_their_own_gates", registered)
        self.assertIn("powers-gametest:refuge_rail_game_tests_one_hand_laid_cart_stops_and_returns_with_its_rider", registered)
        self.assertIn("powers-gametest:hearth_line_game_tests_crouched_rod_finds_the_ash_and_empty_hands_return_to_the_bank", registered)
        self.assertIn("powers-gametest:hearth_line_game_tests_the_three_furnaces_remember_distinct_mouths_in_any_order", registered)
        self.assertIn("powers-gametest:lifeline_game_tests_an_empty_cast_catches_only_the_falling_angler", registered)
        self.assertIn("powers-gametest:lifeline_game_tests_the_hearth_line_finds_only_awilling_friend_through_open_air", registered)
        self.assertIn("powers-gametest:borrowed_seconds_game_tests_healthy_partners_can_borrow_time_but_not_armour", registered)
        self.assertIn("powers-gametest:borrowed_seconds_game_tests_the_self_clock_expires_before_its_spring_can_rewind", registered)
        self.assertIn("powers-gametest:borrowed_seconds_game_tests_a_claim_or_shard_cannot_spend_the_spring", registered)
        self.assertIn("powers-gametest:cinder_passage_game_tests_fish_chooses_the_dry_river_and_empty_hands_bring_you_home", registered)
        self.assertIn("powers-gametest:cinder_signal_game_tests_two_visitors_ground_the_breach_without_enrolling_the_street", registered)
        self.assertIn("powers-gametest:cinder_signal_game_tests_wards_and_broken_supports_cancel_the_signal", registered)
        self.assertIn("powers-gametest:night_index_game_tests_the_sixth_pane_binds_exactly_one_unmarked_book", registered)
        self.assertIn("powers-gametest:night_index_game_tests_a_loan_lets_only_the_reader_see_the_breach", registered)
        self.assertIn("powers-gametest:blackcap_game_tests_changing_the_lens_closes_only_the_river_branch", registered)
        self.assertIn("powers-gametest:blackcap_game_tests_a_real_lamp_and_both_keys_are_needed_to_earth_the_line", registered)
        self.assertIn("powers-gametest:refuge_bell_game_tests_both_names_must_be_read_before_the_watch_takes_bread", registered)
        self.assertIn("powers-gametest:refuge_bell_game_tests_only_the_returning_rescuer_can_share_fire_cover", registered)
        self.assertIn("powers-gametest:refuge_bell_game_tests_a_crouched_stranger_can_accept_cover_but_cannot_borrow_the_bell", registered)
        self.assertIn("powers-gametest:scar_passage_game_tests_the_torch_opens_only_the_outward_journey", registered)
        self.assertIn("powers-gametest:scar_passage_game_tests_only_the_archer_at_the_live_receiver_learns_return_shot", registered)
        self.assertIn("powers-gametest:rainbow_rescue_game_tests_return_shot_braces_only_the_aiming_victim_and_the_stolen_ward_still_lands", registered)
        self.assertIn("powers-gametest:white_rescue_game_tests_only_the_witness_sees_the_tide_and_replay_grants_no_second_mend", registered)
        self.assertIn("powers-gametest:white_rescue_game_tests_only_an_accepted_fresh_offer_buys_time", registered)
        self.assertIn("powers-gametest:white_rescue_game_tests_releasing_the_east_post_forfeits_credit_but_does_not_trap_the_runner", registered)
        self.assertIn("powers-gametest:white_rescue_game_tests_stone_claims_and_amethyst_are_real_barriers", registered)
        self.assertIn("powers-gametest:white_rescue_game_tests_missing_the_guard_allows_retry_and_exit", registered)
        self.assertIn("powers-gametest:glass_proof_game_tests_only_the_accuser_gets_the_key", registered)
        self.assertIn("powers-gametest:glass_proof_game_tests_barriers_and_claims_end_the_hearing", registered)
        self.assertIn("powers-gametest:glass_proof_game_tests_the_door_remembers_its_own_witness", registered)
        self.assertIn("powers-gametest:glass_proof_game_tests_the_carving_needs_torchlight", registered)
        self.assertIn("powers-gametest:glass_proof_game_tests_a_test_visit_leaves_no_key", registered)
        self.assertIn("powers-gametest:rainbow_rescue_game_tests_jump_answers_only_the_warned_theft_and_shares_spyglass_recovery", registered)
        self.assertIn("powers-gametest:stolen_face_game_tests_a_jump_needs_open_sight_and_live_permission", registered)
        self.assertIn("powers-gametest:stolen_face_game_tests_only_the_copy_waits_for_the_first_landing", registered)
        self.assertIn("powers-gametest:witness_lesson_game_tests_both_routes_keep_the_lesson_private", registered)
        self.assertIn("powers-gametest:witness_lesson_game_tests_the_gate_reads_the_river_without_spilling_it", registered)
        self.assertIn("powers-gametest:copper_ward_visit_game_tests_replacement_stone_and_only_effective_paid_calls", registered)
        self.assertIn("powers-gametest:copper_ward_visit_game_tests_six_knocks_and_one_private_answer", registered)
        self.assertIn("powers-gametest:copper_ward_visit_game_tests_testing_skips_the_crossing_but_cannot_reach_through_walls_or_override_claims", registered)
        self.assertIn("powers-gametest:last_crossing_game_tests_the_wrong_crossing_leaves_an_exit_and_the_right_one_needs_awitness", registered)
        self.assertIn("powers-gametest:ferry_mending_game_tests_one_shared_pane_remembers_each_mender", registered)
        self.assertIn("powers-gametest:ferryman_guard_game_tests_one_call_buys_two_bolts_or_eight_seconds", registered)
        self.assertIn("powers-gametest:ferryman_guard_game_tests_locked_blocked_or_unpaid_calls_do_not_spend_or_cast", registered)
        self.assertIn("powers-gametest:ferryman_guard_game_tests_the_caller_cannot_replace_an_existing_ward_or_ignore_consent_or_proxy_claims", registered)
        self.assertIn("powers-gametest:ember_rescue_game_tests_red_pedestal_opens_only_for_the_witness_and_returns_to_the_raft", registered)
        self.assertIn("powers-gametest:ember_rescue_game_tests_no_rescue_through_glass_and_no_stolen_crystal", registered)
        self.assertIn("powers-gametest:pine_lesson_game_tests_two_students_share_the_court_but_never_the_thunder", registered)
        self.assertIn("powers-gametest:pine_lesson_game_tests_wards_timeout_and_departure_erase_the_ink", registered)
        self.assertIn("powers-gametest:hillside_game_tests_bullseye_and_mooring_leave_both_students_an_exit", registered)
        self.assertIn("powers-gametest:hillside_game_tests_a_brush_and_three_locks_open_orange_for_only_one_visitor", registered)
        self.assertIn("powers-gametest:canopy_passage_game_tests_both_passengers_must_be_free_to_travel_at_launch", registered)
        self.assertIn("powers-gametest:canopy_passage_game_tests_consent_belongs_to_these_seats_and_this_mooring", registered)
        self.assertIn("powers-gametest:canopy_passage_game_tests_dismount_protection_ends_with_the_original_descent", registered)
        self.assertIn("powers-gametest:canopy_passage_game_tests_the_current_cannot_take_cargo_or_an_unwilling_creature", registered)
        self.assertIn("powers-gametest:canopy_passage_game_tests_the_sky_stays_closed_to_an_unsafe_pool_or_astolen_ticket", registered)
        self.assertIn("powers-gametest:canopy_passage_game_tests_two_boats_take_separate_drops_and_keep_their_own_crews", registered)
        self.assertIn("powers-gametest:glen_game_tests_still_sea_flower_and_lodestone_leave_the_companion_behind", registered)
        self.assertIn("powers-gametest:glen_game_tests_only_the_clock_bearer_crosses_from_rose_landing", registered)
        self.assertIn("powers-gametest:glen_game_tests_the_sheep_waits_for_space_and_remembers_only_the_thrower", registered)
        self.assertIn("powers-gametest:glen_game_tests_three_lanes_check_each_visitor_and_never_fallback_through_amissing_floor", registered)
        self.assertIn("powers-gametest:glen_offerings_game_tests_neighbouring_players_can_feed_the_same_sheep_without_losing_either_offering", registered)
        self.assertIn("powers-gametest:glen_offerings_game_tests_ordinary_pink_dye_remains_shareable_on_the_still_sea", registered)
        self.assertIn("powers-gametest:irisfall_game_tests_market_samples_are_separate_and_no_counter_eats_items", registered)
        self.assertIn("powers-gametest:irisfall_game_tests_read_inside_and_make_the_promise_in_the_garden", registered)
        self.assertIn("powers-gametest:irisfall_game_tests_the_crane_only_lifts_willing_survivors", registered)
        self.assertIn("powers-gametest:prism_fusion_game_tests_custom_stack_sizes_cannot_lose_or_duplicate_the_output", registered)
        self.assertIn("powers-gametest:prism_fusion_game_tests_guards_recheck_every_socket_and_every_ingredient_at_payment", registered)
        self.assertIn("powers-gametest:prism_fusion_game_tests_the_notes_and_the_price_belong_to_one_visitor", registered)
        self.assertIn("powers-gametest:tide_keeper_game_tests_a_broken_or_blocked_landing_leaves_the_reader_in_the_library", registered)
        self.assertIn("powers-gametest:tide_keeper_game_tests_a_divers_charm_never_replaces_equipment_or_spills_to_others", registered)
        self.assertIn("powers-gametest:tide_keeper_game_tests_an_amethyst_or_claimed_shrine_cannot_be_siphoned", registered)
        self.assertIn("powers-gametest:tide_keeper_game_tests_each_oratory_keeps_its_own_name_and_green_is_personal", registered)
        self.assertIn("powers-gametest:tide_keeper_game_tests_the_keeper_allows_an_early_exit_and_never_takes_the_stone", registered)
        self.assertIn("powers-gametest:tide_keeper_game_tests_the_library_lever_opens_only_for_its_own_visitor", registered)
        self.assertIn("powers-gametest:life_bloom_roots_game_tests_green_breaks_one_volley_and_leaves_arecovery_window", registered)
        self.assertIn("powers-gametest:life_bloom_roots_game_tests_obstruction_protection_and_ownership_leave_the_blessing_intact", registered)
        self.assertIn("powers-gametest:life_bloom_roots_game_tests_pauses_local_growth_but_never_owns_the_ground", registered)
        self.assertIn("powers-gametest:ferryman_lamp_game_tests_borrowed_clock_reads_only_in_light", registered)
        self.assertIn("powers-gametest:ferryman_lamp_game_tests_no_reading_through_stone_or_across_aclaim", registered)
        self.assertIn("powers-gametest:ferryman_lamp_game_tests_only_the_reader_gets_the_bearing", registered)
        self.assertIn("powers-gametest:ferryman_lamp_game_tests_the_lamp_needs_the_readers_own_borrowed_light", registered)
        self.assertIn("powers-gametest:light_bench_rite_game_tests_claims_movement_and_suppression_break_the_circuit", registered)
        self.assertIn("powers-gametest:light_bench_rite_game_tests_two_pairs_of_hands_use_one_bench", registered)
        self.assertIn("powers-gametest:beacon_rescue_game_tests_one_block_of_real_cover_and_an_interrupted_escape", registered)
        self.assertIn("powers-gametest:beacon_rescue_game_tests_two_orange_footprints_return_to_the_drain", registered)
        self.assertIn("powers-gametest:beacon_salmon_game_tests_only_the_rescuers_hear_the_salmon", registered)
        self.assertIn("powers-gametest:kingdom_passage_game_tests_beacon_coast_waystep_reaches_the_pier_across_chunks", registered)
        self.assertIn("powers-gametest:kingdom_passage_game_tests_ash_meadow_waystep_honours_the_marker_and_claims", registered)
        self.assertIn("powers-gametest:meadow_guide_game_tests_one_field_two_visitors", registered)
        self.assertIn("powers-gametest:second_breath_game_tests_breathe_once_across_areal_rejoin", registered)
        self.assertIn("powers-gametest:snow_return_game_tests_claims_suppression_withdrawal_and_replacement_during_the_jump", registered)
        self.assertIn("powers-gametest:snow_return_game_tests_broken_minute_keeps_the_escape_personal", registered)
        self.assertIn("powers-gametest:summit_table_game_tests_two_questions_at_the_empty_place", registered)
        self.assertIn("powers-gametest:shadow_watch_game_tests_a_whisper_never_gives_shadow_away", registered)
        self.assertIn("powers-gametest:council_favours_game_tests_four_small_favours", registered)
        self.assertIn("powers-gametest:last_bell_game_tests_fireball_rescue_honours_consent_walls_and_suppression", registered)
        self.assertIn("powers-gametest:last_bell_game_tests_pause_only_the_incoming_volley_then_restore_its_flight", registered)
        self.assertIn("powers-gametest:pig_trail_game_tests_two_visitors_one_runaway", registered)
        self.assertIn("powers-gametest:second_colour_game_tests_read_the_reflection_and_reverse_two_gifts", registered)
        self.assertIn("powers-gametest:sword_watch_game_tests_two_watchers_must_save_their_own_gates", registered)
        self.assertIn("powers-gametest:stolen_face_game_tests_two_faces_only_one_breath", registered)
        self.assertIn("powers-gametest:lens_lesson_game_tests_private_images_and_fuse", registered)
        self.assertIn("powers-gametest:exile_record_game_tests_exile_offering_is_personal_and_leaves_books_alone", registered)
        self.assertIn("powers-gametest:star_sight_game_tests_only_the_observer_learns_the_hidden_bearing", registered)
        self.assertIn("powers-gametest:great_register_game_tests_private_lessons", registered)
        self.assertIn("powers-gametest:cinder_countermand_game_tests_golden_disguise_and_false_orange", registered)
        self.assertIn("powers-gametest:white_passage_game_tests_brush_out_and_empty_hand_back", registered)
        self.assertIn("powers-gametest:white_witness_game_tests_two_readers_keep_different_promises", registered)
        self.assertIn("powers-gametest:lockup_game_tests_two_prisoners_one_target", registered)
        self.assertIn("powers-gametest:first_vessel_telegraph_game_tests_yellow_volunteers_cover_the_dark_court_beam", registered)
        self.assertIn("powers-gametest:orange_inquiry_game_tests_the_hall_shelters_its_guests", registered)
        self.assertIn("powers-gametest:glass_lesson_game_tests_two_readers_trace_the_rescue", registered)
        self.assertIn("powers-gametest:crystal_ledger_game_tests_personal_sockets_never_deposit_or_share", registered)
        self.assertIn("powers-gametest:second_pulse_game_tests_two_keepers_choose_at_the_same_heart", registered)
        self.assertIn("powers-gametest:tulip_trail_game_tests_three_stems_still_need_seven_more", registered)
        self.assertIn("powers-gametest:chamber_gifts_game_tests_each_chamber_trusts_its_own_visitor", registered)
        self.assertIn("powers-gametest:keepers_escape_game_tests_the_keeper_follows_only_his_escort", registered)
        self.assertIn("powers-gametest:rainbow_rescue_game_tests_fused_crystal_requires_all_fares_and_the_right_mode", registered)
        self.assertIn("powers-gametest:rainbow_rescue_game_tests_nearest_consenting_rescuer_intercepts_the_actual_stolen_gift", registered)
        self.assertIn("powers-gametest:indigo_passage_game_tests_only_the_high_dive_opens_the_sea_and_the_beam_brings_you_back", registered)
        self.assertIn("powers-gametest:still_sea_trial_game_tests_the_still_sea_tests_only_the_jumper", registered)
        self.assertIn("powers-gametest:larkspur_bridge_game_tests_two_bells_one_deck", registered)
        self.assertIn("powers-gametest:larkspur_siege_game_tests_two_guns_one_bluff", registered)
        self.assertIn("powers-gametest:larkspur_guardhouse_game_tests_three_cells_mend_only_the_paid_damaged_ward", registered)
        self.assertIn("powers-gametest:sunspire_decoy_game_tests_personal_batteries_and_one_outer_latch", registered)
        self.assertIn("powers-gametest:orange_inquiry_game_tests_two_witnesses_one_seal", registered)
        self.assertIn("powers-gametest:dry_storm_game_tests_two_readers_hear_their_own_storm", registered)
        self.assertIn("powers-gametest:temple_door_game_tests_two_travellers_open_only_the_original_door", registered)
        self.assertIn("powers-gametest:temple_rite_game_tests_two_travellers_earn_their_own_seven_colours", registered)
        self.assertIn("powers-gametest:temple_flight_game_tests_seven_figures_leave_no_bodies", registered)
        self.assertIn("powers-gametest:harbour_orders_game_tests_six_stops_keep_two_couriers_separate", registered)
        self.assertIn("powers-gametest:vault_wake_game_tests_two_travellers_wake_only_one_defender", registered)
        self.assertIn("powers-gametest:vault_passage_game_tests_only_the_awakened_can_cross_to_ember_lodge", registered)
        self.assertIn("powers-gametest:kingdom_passage_game_tests_compass_teaches_all_seven_counters_without_granting_fares", registered)
        self.assertIn("powers-gametest:first_vessel_telegraph_game_tests_seven_thrones_can_recall_only_their_own_gift", registered)
        self.assertIn("powers-gametest:powers_game_tests_energy_drain_cannot_siphon_its_own_body", registered)
        self.assertIn("powers-gametest:powers_game_tests_energy_drain_rejected_finish_gives_no_energy_or_wither", registered)

    def test_identifier_conversion_matches_fabric_lower_to_upper_boundaries(self):
        self.assertEqual("p1acceptance_game_tests",
                         RUNNER.snake_case("P1AcceptanceGameTests"))
        self.assertEqual("accepts_aplayer", RUNNER.snake_case("acceptsAPlayer"))

    def test_duplicate_discovered_ids_are_rejected(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            source = root / "src/gametest/java/com/example/DuplicateGameTests.java"
            source.parent.mkdir(parents=True)
            source.write_text("""
                import net.fabricmc.fabric.api.gametest.v1.GameTest;
                public final class DuplicateGameTests {
                    @GameTest public void sameCase() {}
                    @GameTest public void sameCase() {}
                }
                """, encoding="utf-8")
            manifest = root / "src/gametest/resources/fabric.mod.json"
            manifest.parent.mkdir(parents=True)
            manifest.write_text("""
                {"entrypoints": {"fabric-gametest": [
                  "com.example.DuplicateGameTests"
                ], "fabric-client-gametest": []}}
                """, encoding="utf-8")
            with self.assertRaisesRegex(ValueError, "duplicate"):
                RUNNER.discover_test_ids(root)

    def test_failure_stops_following_children_and_retains_raw_log(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            logs = root / "logs"
            first = subprocess.CompletedProcess([], 1, "raw failure", "")
            with mock.patch.object(RUNNER.subprocess, "run", return_value=first) as run:
                with self.assertRaisesRegex(RuntimeError, "first_case"):
                    RUNNER.run_tests(root, ["powers-gametest:first_case",
                                            "powers-gametest:second_case"], logs)

            self.assertEqual(1, run.call_count)
            self.assertEqual("raw failure", (logs / "001-first_case.log").read_text())

    def test_success_returns_complete_sorted_inventory(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            logs = root / "logs"
            def simulate(command, **kwargs):
                test = next(arg.split("=", 1)[1] for arg in command if arg.startswith("-PgameTestFilter="))
                self.assertIn("--rerun", command)
                self.assertNotIn("--rerun-tasks", command)
                return subprocess.CompletedProcess(command, 0,
                    f"Will run tests matching {test} (1 tests)\nAll 1 required tests passed :)\nBUILD SUCCESSFUL", "")

            with mock.patch.object(RUNNER.subprocess, "run", side_effect=simulate):
                passed = RUNNER.run_tests(root, ["powers-gametest:z_case",
                                                 "powers-gametest:a_case"], logs)

            self.assertEqual(["powers-gametest:a_case", "powers-gametest:z_case"], passed)
            self.assertTrue((logs / "001-a_case.log").is_file())
            self.assertTrue((logs / "002-z_case.log").is_file())

    def test_zero_exit_without_single_test_success_is_rejected(self):
        for output in ("BUILD SUCCESSFUL", "All 2 required tests passed :)\nBUILD SUCCESSFUL"):
            with self.subTest(output=output), tempfile.TemporaryDirectory() as directory:
                root = Path(directory)
                result = subprocess.CompletedProcess([], 0, output, "")
                with mock.patch.object(RUNNER.subprocess, "run", return_value=result):
                    with self.assertRaisesRegex(RuntimeError, "single-test"):
                        RUNNER.run_tests(root, ["minecraft:always_pass"], root / "logs")

    def test_unrelated_bootstrap_pass_cannot_stand_in_for_requested_case(self):
        with tempfile.TemporaryDirectory() as directory:
            output = ("Will run tests matching minecraft:always_pass (1 tests)\n"
                      "All 1 required tests passed :)\nBUILD SUCCESSFUL")
            result = subprocess.CompletedProcess([], 0, output, "")
            with mock.patch.object(RUNNER.subprocess, "run", return_value=result):
                with self.assertRaisesRegex(RuntimeError, "single-test"):
                    RUNNER.run_tests(Path(directory), ["powers-gametest:expected"], Path(directory) / "logs")

    def test_ci_shards_partition_every_registered_id_exactly_once(self):
        tests = RUNNER.discover_test_ids(ROOT)
        shards = [RUNNER.shard(tests, i, 12) for i in range(12)]
        self.assertEqual(tests, sorted(case for group in shards for case in group))
        small, extra = divmod(len(tests), len(shards))
        self.assertEqual([small] * (len(shards) - extra) + [small + 1] * extra, sorted(map(len, shards)))
        for index, count in ((-1, 12), (12, 12), (0, 0), (0, len(tests) + 1)):
            with self.assertRaises(ValueError):
                RUNNER.shard(tests, index, count)

    def test_existing_evidence_is_never_overwritten(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            logs = root / "logs"
            logs.mkdir()
            evidence = logs / "001-always_pass.log"
            evidence.write_text("original evidence")
            with mock.patch.object(RUNNER.subprocess, "run") as run:
                with self.assertRaisesRegex(ValueError, "not empty"):
                    RUNNER.run_tests(root, ["minecraft:always_pass"], logs)
            run.assert_not_called()
            self.assertEqual("original evidence", evidence.read_text())

    def test_gradle_contract_registers_authoritative_task_and_check_dependency(self):
        build = (ROOT / "build.gradle").read_text(encoding="utf-8")
        self.assertIn('tasks.register("runDeterministicGameTests", Exec)', build)
        self.assertIn('dependsOn("runDeterministicGameTests")', build)
        self.assertIn('dependency != "runGameTest"', build)
        self.assertIn('deterministicGameTestFilter', build)


if __name__ == "__main__":
    unittest.main()
