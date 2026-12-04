package onl.tesseract.core.sit;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.type.Slab;
import org.bukkit.entity.Player;

public enum SeatBlock {
    Slabs {
        @Override
        public boolean matches(Block block) {
            return block.getType().toString().contains("SLAB") && isTopBlockFree(block)
                    && ((Slab) block.getBlockData()).getType() == Slab.Type.BOTTOM;
        }
    },
    Campfire {
        @Override
        public boolean matches(Block block) {
            return block.getType() == Material.CAMPFIRE && isTopBlockFree(block)
                    && !((org.bukkit.block.data.type.Campfire) block.getBlockData()).isLit();
        }
    },
    Stairs {
        @Override
        public boolean matches(Block block) {
            return block.getType().toString().contains("STAIRS") && isTopBlockFree(block)
                    && ((org.bukkit.block.data.type.Stairs) block.getBlockData()).getHalf() == Bisected.Half.BOTTOM;
        }

        @Override
        public float getSitRotation(Block block, Player player) {
            Directional data = (Directional) block.getBlockData();
            return switch (data.getFacing()) {
                case NORTH -> 0f;
                case SOUTH -> 180f;
                case EAST -> 90f;
                case WEST -> -90f;
                default -> super.getSitRotation(block, player);
            };
        }
    };

    public abstract boolean matches(Block block);

    public Location getSitLocation(Block block) {
        return block.getLocation().add(0.5, -0.4, 0.5);
    }

    public float getSitRotation(Block block, Player player) {
        return player.getLocation().getYaw();
    }

    protected boolean isTopBlockFree(Block block) {
        return !block.getRelative(BlockFace.UP).getType().isSolid();
    }
}
