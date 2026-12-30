package com.powers.realm;

import com.mojang.math.Transformation;
import com.powers.PowersEntities;
import com.powers.entity.KingdomCitizen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.ProblemReporter;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/** Block displays have no collision. Even the glass never changes what a second visitor sees or can mine. */
final class GlassFigures {
	private final ServerPlayer reader;
	private final List<Integer> ids=new ArrayList<>(20);
	private final int[] residents=new int[3];

	GlassFigures(ServerPlayer reader) { this.reader=reader; }

	private int show(Entity model,Vec3 at,float yaw) {
		int id=reader.level().getNextEntityId();
		ids.add(id);
		reader.connection.send(new ClientboundAddEntityPacket(id,model.getUUID(),at.x,at.y,at.z,
				0,yaw,model.getType(),0,Vec3.ZERO,yaw));
		var data=model.getEntityData().getNonDefaultValues();
		if (data!=null) reader.connection.send(new ClientboundSetEntityDataPacket(id,data));
		return id;
	}

	void citizen(int i,BlockPos pos) {
		var figure=new KingdomCitizen(PowersEntities.KINGDOM_CITIZEN,reader.level());
		figure.settle(ColourKingdom.ORANGE,pos,false);
		residents[i]=show(figure,Vec3.atBottomCenterOf(pos),-90+(i-1)*36);
	}

	void piece(Vec3 at,Block block,float width,float height,float depth) {
		var tag=new CompoundTag();
		tag.put(Display.BlockDisplay.TAG_BLOCK_STATE,NbtUtils.writeBlockState(block.defaultBlockState()));
		// The bounding point can be across a courtyard from the closest visible edge.
		if (Math.max(width,height)>5) tag.putFloat("view_range",3.0F);
		tag.store("transformation",Transformation.EXTENDED_CODEC,
				new Transformation(null,null,new Vector3f(width,height,depth),null));
		var image=new Display.BlockDisplay(EntityTypes.BLOCK_DISPLAY,reader.level());
		image.load(TagValueInput.create(ProblemReporter.DISCARDING,reader.registryAccess(),tag));
		show(image,at,0);
	}

	void craft(BlockPos pos,boolean brick) {
		// A brick lintel or the two ends of a beam above the maker's head.
		var top=Vec3.atBottomCenterOf(pos).add(-.38,2.21,-.85);
		piece(top,brick?Blocks.BRICKS:Blocks.BIRCH_PLANKS,.76F,.49F,1.7F);
		for (int s:new int[]{0,1})
			piece(top.add(.11,-.33,s*1.32),brick?Blocks.CHISELED_STONE_BRICKS:Blocks.STRIPPED_OAK_WOOD,.54F,.33F,.38F);
	}

	void cage(BlockPos pos) {
		var edge=Vec3.atBottomCenterOf(pos).add(-.99,0,-.99);
		for (int i:new int[]{0,1}) {
			for (int j:new int[]{0,1})
				piece(edge.add(i*1.72,0,j*1.72),Blocks.CONCRETE.orange(),.26F,2.8F,.26F);
			piece(edge.add(.07+i*1.76,0,.26),Blocks.GLASS,.08F,2.79F,1.46F);
			piece(edge.add(.26,0,.07+i*1.76),Blocks.GLASS,1.46F,2.79F,.08F);
		}
		piece(edge.add(.08,2.78,.08),Blocks.STAINED_GLASS.orange(),1.82F,.08F,1.82F);
	}

	void vanish(int index) {
		reader.connection.send(new ClientboundRemoveEntitiesPacket(residents[index]));
		ids.remove(Integer.valueOf(residents[index]));
	}

	void clear() {
		if (!reader.hasDisconnected()) reader.connection.send(new ClientboundRemoveEntitiesPacket(ids.stream().mapToInt(i->i).toArray()));
		ids.clear();
	}
}
