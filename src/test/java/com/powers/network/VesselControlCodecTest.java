package com.powers.network;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Input edges, authority, and hotbar limits must survive the actual play codecs. */
final class VesselControlCodecTest {
	private static final UUID SESSION = UUID.fromString("fa32de22-39c4-4e31-92ab-dc120f506905");

	@BeforeAll
	static void bootstrap() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static <T> void roundTrip(StreamCodec<RegistryFriendlyByteBuf, T> codec, T value) {
		var raw = Unpooled.buffer();
		try {
			var buf = new RegistryFriendlyByteBuf(raw, RegistryAccess.EMPTY);
			codec.encode(buf, value);
			assertEquals(value, codec.decode(buf));
			assertEquals(0, buf.readableBytes());
		} finally {
			raw.release();
		}
	}

	@Test
	void allControlEdgesRetainTheirSession() {
		for (int slot = 0; slot < 9; slot++) for (int power = -1; power < 3; power++) {
			for (int attack : new int[] {-2, -1, 0, 7201}) for (boolean use : new boolean[] {false, true}) {
				var frame = new VesselControlPackets.InputPayload(22L, 1, -1, true, false,
						-130, 89, slot, attack, use, power, SESSION);
				assertTrue(frame.valid());
				roundTrip(VesselControlPackets.InputPayload.STREAM_CODEC, frame);
			}
		}
		roundTrip(VesselControlPackets.ReleasePayload.STREAM_CODEC, new VesselControlPackets.ReleasePayload(SESSION));
		roundTrip(VesselControlPackets.ReleasePayload.STREAM_CODEC,
				new VesselControlPackets.ReleasePayload(VesselControlPackets.NO_SESSION));
	}

	@Test
	void rejectInvalidFramesBeforeUpdatingSequenceOrMovement() {
		assertFalse(new VesselControlPackets.InputPayload(0, 0, 0, false, false, 0, 0, 0, -1,
				VesselControlPackets.NO_SESSION).valid());
		for (int slot : new int[] {-1, 9}) {
			assertFalse(new VesselControlPackets.InputPayload(1, 0, 0, false, false, 0, 0, slot, -1, SESSION).valid());
		}
		for (int power : new int[] {-2, 3}) {
			assertFalse(new VesselControlPackets.InputPayload(1, 0, 0, false, false, 0, 0, 0, -1,
					true, power, SESSION).valid());
		}
		assertFalse(new VesselControlPackets.InputPayload(1, 0, 0, false, false, 0, 0, 0, -3, SESSION).valid());
		assertFalse(new VesselControlPackets.InputPayload(1, 0, Float.NaN, false, false, 0, 0, 0, -1, SESSION).valid());
		assertFalse(new VesselControlPackets.InputPayload(1, 0, 0, false, false, Float.POSITIVE_INFINITY, 0, 0, -1, SESSION).valid());
	}

	@Test
	void privateLoadoutAndExitAreDistinct() {
		var first = new VesselControlPackets.Slot("powers:lightning_strike", 13);
		var second = new VesselControlPackets.Slot("powers:flight", 0);
		var third = new VesselControlPackets.Slot("", 0);
		var state = new VesselControlPackets.StatePayload(SESSION, 147, 8, 64, first, second, third);
		assertTrue(state.playerHost());
		roundTrip(VesselControlPackets.StatePayload.STREAM_CODEC, state);
		roundTrip(VesselControlPackets.StatePayload.STREAM_CODEC, VesselControlPackets.StatePayload.OFF);
		assertFalse(VesselControlPackets.StatePayload.OFF.active());
	}

	@Test
	void clickKeepsItsAimAndEquipmentWhenMovementArrivesInTheSameTick() {
		UUID owner = UUID.randomUUID();
		var sequence = new VesselControlSequence();
		var move = new VesselControlPackets.InputPayload(1, 1, 0, false, false, 2, 4, 1, -1, SESSION);
		var sword = new VesselControlPackets.InputPayload(2, 0, 0, false, false, 8, 15, 3, -2, SESSION);
		var newerMove = new VesselControlPackets.InputPayload(3, 0, 1, false, false, 45, 0, 5, -1, SESSION);
		assertTrue(sequence.offer(owner, move));
		assertEquals(move, sequence.poll(owner, 10));
		assertTrue(sequence.offer(owner, sword));
		assertNull(sequence.poll(owner, 10));
		assertTrue(sequence.offer(owner, newerMove));
		assertFalse(sequence.offer(owner, sword));
		assertNull(sequence.poll(owner, 10));
		assertEquals(sword, sequence.poll(owner, 11));
		assertNull(sequence.poll(owner, 11));
		assertFalse(sequence.offer(owner, newerMove));
		assertTrue(sequence.pendingOwners().isEmpty());
	}

	@Test
	void pendingCastsNeverCrossTheSessionBoundary() {
		UUID owner = UUID.randomUUID();
		var sequence = new VesselControlSequence();
		var cast = new VesselControlPackets.InputPayload(7, 0, 0, false, false, 0, 0, 0, -1, false, 1, SESSION);
		var other = new VesselControlPackets.InputPayload(8, 0, 0, false, false, 0, 0, 0, -2, UUID.randomUUID());
		assertTrue(sequence.offer(owner, cast));
		assertFalse(sequence.offer(owner, other));
		sequence.clear(owner);
		assertNull(sequence.poll(owner, 18));
		assertTrue(sequence.offer(owner, other));
		sequence.clearAll();
		assertTrue(sequence.pendingOwners().isEmpty());
	}

	@Test
	void fullMovementBudgetCannotStarveReturn() {
		var limiter = new PacketRateLimiter();
		for (int i = 0; i < PacketRateLimiter.Lane.VESSEL_CONTROL.limit(); i++)
			assertTrue(limiter.allow(SESSION, PacketRateLimiter.Lane.VESSEL_CONTROL, 10));
		assertFalse(limiter.allow(SESSION, PacketRateLimiter.Lane.VESSEL_CONTROL, 10));
		assertTrue(limiter.allow(SESSION, PacketRateLimiter.Lane.VESSEL_RELEASE, 10));
	}
}
