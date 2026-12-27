package studio.veyl.vslimiter;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.scheduler.BukkitTask;
import java.util.*;

public final class LimiterManager {
    private final VSLimiterPlugin plugin; private final DataStore data;
    private final Map<String,Integer> pulses=new HashMap<>(), pistonMoves=new HashMap<>();
    private final Map<String,Long> warnings=new HashMap<>();
    private BukkitTask resetTask;
    private static final Set<Material> REDSTONE=EnumSet.of(Material.REDSTONE_WIRE,Material.REPEATER,Material.COMPARATOR,Material.OBSERVER,Material.PISTON,Material.STICKY_PISTON,Material.HOPPER,Material.DISPENSER,Material.DROPPER,Material.REDSTONE_TORCH,Material.REDSTONE_WALL_TORCH,Material.LEVER,Material.DAYLIGHT_DETECTOR);
    public LimiterManager(VSLimiterPlugin plugin,DataStore data){this.plugin=plugin;this.data=data;reloadSettings();}
    public void reloadSettings(){data.ensureDefaults();}
    public void startTasks(){resetTask=plugin.getServer().getScheduler().runTaskTimer(plugin,()->{pulses.clear();pistonMoves.clear();data.save();},20L,Math.max(1L,plugin.getConfig().getLong("general.counter-reset-ticks",20L)));}
    public void shutdown(){if(resetTask!=null)resetTask.cancel();data.save();}
    public boolean bypass(Player p){return p.hasPermission(plugin.getConfig().getString("permissions.bypass","vslimiter.bypass"))||p.hasPermission("fblimiter.bypass");}
    public boolean admin(Player p){return p.hasPermission(plugin.getConfig().getString("permissions.admin","vslimiter.admin"))||p.hasPermission("fblimiter.admin");}
    public int limit(String key){return data.limit(key);}
    public void setLimit(String key,int value){data.limit(key,value);data.save();}
    public void resetLimits(){data.resetLimits();data.ensureDefaults();data.save();}
    public long stat(String key){return data.stat(key);}
    public void increment(String key){data.increment(key);}
    public void resetStats(){data.resetStats();data.save();}
    public String chunkKey(Location l){Chunk c=l.getChunk();return l.getWorld().getName()+":"+c.getX()+","+c.getZ();}
    public String chunkKey(Block b){return chunkKey(b.getLocation());}
    public int[] countChunkBlocks(Block target){
        int red=0,hoppers=0,pistons=0;Chunk chunk=target.getChunk();World world=target.getWorld();
        int radius=Math.max(1,plugin.getConfig().getInt("general.block-scan.radius",24));
        int minX=Math.max(chunk.getX()<<4,target.getX()-radius),maxX=Math.min((chunk.getX()<<4)+15,target.getX()+radius);
        int minZ=Math.max(chunk.getZ()<<4,target.getZ()-radius),maxZ=Math.min((chunk.getZ()<<4)+15,target.getZ()+radius);
        int minY=Math.max(world.getMinHeight(),target.getY()-radius),maxY=Math.min(world.getMaxHeight()-1,target.getY()+radius),r2=radius*radius;
        for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++)for(int y=minY;y<=maxY;y++){
            int dx=x-target.getX(),dy=y-target.getY(),dz=z-target.getZ();if(dx*dx+dy*dy+dz*dz>r2)continue;
            Material m=world.getBlockAt(x,y,z).getType();if(REDSTONE.contains(m))red++;if(m==Material.HOPPER)hoppers++;
            if(m==Material.PISTON||m==Material.STICKY_PISTON||m==Material.OBSERVER)pistons++;
        }return new int[]{red,hoppers,pistons};
    }
    public boolean isHopper(Block b){return b.getType()==Material.HOPPER;}
    public boolean isPistonObserver(Block b){Material m=b.getType();return m==Material.PISTON||m==Material.STICKY_PISTON||m==Material.OBSERVER;}
    public boolean isRedstone(Block b){return REDSTONE.contains(b.getType());}
    public int nearbyCount(Entity center,double radius,Class<?> type){
        int count=0;for(Entity e:center.getNearbyEntities(radius,radius,radius))if(type.isInstance(e)&&e.getLocation().distanceSquared(center.getLocation())<=radius*radius)count++;return count;
    }
    public void redstone(BlockRedstoneEvent event){String key=chunkKey(event.getBlock());int n=pulses.merge(key,1,Integer::sum);if(n>limit("redstone-pulses")){data.increment("redstone-warnings");warn(key,"redstone");}}
    public boolean piston(Block block){String key=chunkKey(block);int n=pistonMoves.merge(key,1,Integer::sum);if(n>limit("piston-moves")){data.increment("piston-cancels");warn(key,"piston");return true;}return false;}
    private void warn(String key,String type){
        long now=System.currentTimeMillis(),cooldown=plugin.getConfig().getLong("general.warning-cooldown-seconds",10)*1000L;
        if(now-warnings.getOrDefault(key,0L)<cooldown)return;warnings.put(key,now);
        for(Player p:Bukkit.getOnlinePlayers())if(admin(p)){String msg=data.message(p,type.equals("redstone")?"staff-redstone":"staff-piston").replace("{chunk}",key);p.sendMessage(plugin.color(plugin.prefix(p)+msg));p.sendActionBar(plugin.color("&cVSLimiter &8» "+msg));p.sendTitle("§cVSLimiter Alert",msg.replace('&','§'),5,35,10);p.playSound(p.getLocation(),Sound.BLOCK_NOTE_BLOCK_BASS,1f,.6f);}
    }
    public int clearItems(Player p){int removed=0;double r=limit("check-radius");for(Entity e:p.getNearbyEntities(r,r,r))if(e instanceof Item item&&item.getLocation().distanceSquared(p.getLocation())<=r*r){item.remove();removed++;}return removed;}
}