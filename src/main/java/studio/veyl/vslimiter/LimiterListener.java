package studio.veyl.vslimiter;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.inventory.*;

public final class LimiterListener implements Listener {
    private final VSLimiterPlugin plugin;private final LimiterManager manager;private final LimiterGui gui;
    public LimiterListener(VSLimiterPlugin p,LimiterManager m,LimiterGui g){plugin=p;manager=m;gui=g;}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void place(BlockPlaceEvent e){
        Player p=e.getPlayer();if(manager.bypass(p)||!plugin.getConfig().getBoolean("general.block-scan.enabled",true))return;
        Block b=e.getBlockPlaced();
        if(!manager.isRedstone(b)&&!manager.isHopper(b)&&!manager.isPistonObserver(b))return;
        int[] counts=manager.countChunkBlocks(b);
        if(plugin.getConfig().getBoolean("general.limits-enabled.hoppers",true)&&manager.isHopper(b)&&counts[1]>manager.limit("hoppers")){e.setCancelled(true);manager.increment("blocked-hoppers");deny(p,"deny-hopper","hoppers");}
        else if(plugin.getConfig().getBoolean("general.limits-enabled.piston-observer",true)&&manager.isPistonObserver(b)&&counts[2]>manager.limit("piston-observer")){e.setCancelled(true);manager.increment("blocked-piston-place");deny(p,"deny-piston","piston-observer");}
        else if(plugin.getConfig().getBoolean("general.limits-enabled.redstone-blocks",true)&&manager.isRedstone(b)&&counts[0]>manager.limit("redstone-blocks")){e.setCancelled(true);manager.increment("blocked-redstone");deny(p,"deny-redstone","redstone-blocks");}
    }
    private void deny(Player p,String key,String limit){
        String m=plugin.data().message(p,key).replace("{limit}",String.valueOf(manager.limit(limit)));
        p.sendMessage(plugin.color(plugin.prefix(p)+m));p.sendActionBar(plugin.color("&cLimit reached &8» "+m));
        p.sendTitle("§cLimit reached",m.replace('&','§'),5,35,10);p.playSound(p.getLocation(),Sound.ENTITY_VILLAGER_NO,1,1);
    }
    @EventHandler(ignoreCancelled=true) public void redstone(BlockRedstoneEvent e){if(plugin.getConfig().getBoolean("general.limits-enabled.redstone-pulses",true))manager.redstone(e);}
    @EventHandler(ignoreCancelled=true) public void extend(BlockPistonExtendEvent e){if(plugin.getConfig().getBoolean("general.limits-enabled.piston-moves",true)&&manager.piston(e.getBlock()))e.setCancelled(true);}
    @EventHandler(ignoreCancelled=true) public void retract(BlockPistonRetractEvent e){if(plugin.getConfig().getBoolean("general.limits-enabled.piston-moves",true)&&manager.piston(e.getBlock()))e.setCancelled(true);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void spawn(CreatureSpawnEvent e){
        Entity entity=e.getEntity();double r=manager.limit("check-radius");
        if(plugin.getConfig().getBoolean("general.limits-enabled.monsters",true)&&entity instanceof Monster&&manager.nearbyCount(entity,r,Monster.class)+1>manager.limit("monsters")){e.setCancelled(true);manager.increment("monster-blocked");}
        else if(plugin.getConfig().getBoolean("general.limits-enabled.animals",true)&&entity instanceof Animals&&manager.nearbyCount(entity,r,Animals.class)+1>manager.limit("animals")){e.setCancelled(true);manager.increment("animal-blocked");}
        else if(plugin.getConfig().getBoolean("general.limits-enabled.villagers",true)&&entity instanceof Villager&&manager.nearbyCount(entity,r,Villager.class)+1>manager.limit("villagers")){e.setCancelled(true);manager.increment("villager-blocked");}
    }
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void itemSpawn(ItemSpawnEvent e){
        if(!plugin.getConfig().getBoolean("general.limits-enabled.dropped-items",true))return;
        double r=manager.limit("check-radius");
        if(manager.nearbyCount(e.getEntity(),r,Item.class)+1>manager.limit("dropped-items")){e.setCancelled(true);manager.increment("item-blocked");}
    }
    @EventHandler public void click(InventoryClickEvent e){
        if(!(e.getWhoClicked() instanceof Player p)||!(e.getView().getTopInventory().getHolder() instanceof LimiterHolder holder))return;
        e.setCancelled(true);if(e.getRawSlot()<0||e.getRawSlot()>=e.getView().getTopInventory().getSize())return;
        int slot=e.getRawSlot();
        switch(holder.page()){
            case "language"->{
                String[] codes={"cz","en","sk","de","pl"};int[] slots={10,12,14,16,22};
                for(int i=0;i<slots.length;i++)if(slot==slots[i]){
                    plugin.data().language(p,codes[i]);p.sendMessage(plugin.color(plugin.prefix(p)+plugin.data().message(p,"lang-changed")));
                    p.playSound(p.getLocation(),Sound.ENTITY_PLAYER_LEVELUP,1,1.4f);
                    if(manager.admin(p))gui.openMain(p);else gui.openLanguage(p);return;
                }
                if(slot==27&&manager.admin(p))gui.openMain(p);else if(slot==35)p.closeInventory();
            }
            case "main"->{
                if(!manager.admin(p)){p.closeInventory();p.sendMessage(plugin.color(plugin.prefix(p)+plugin.data().message(p,"no-perm")));return;}
                switch(slot){case 12->gui.openScan(p);case 14->gui.openSettings(p,false);case 16->gui.openStats(p);case 22->gui.openLanguage(p);case 34->{gui.clearItems(p);gui.openMain(p);}case 40->p.closeInventory();}
            }
            case "scan"->{switch(slot){case 30->gui.openScan(p);case 32->{gui.clearItems(p);gui.openScan(p);}case 36->gui.openMain(p);case 40->p.closeInventory();}}
            case "stats"->{if(slot==31){manager.resetStats();p.sendMessage(plugin.color(plugin.prefix(p)+plugin.data().message(p,"stats-reset-msg")));gui.openStats(p);}else if(slot==27)gui.openMain(p);else if(slot==35)p.closeInventory();}
            case "settings-blocks"->{
                if(slot==45)gui.openMain(p);else if(slot==49)p.closeInventory();else if(slot==53)gui.openSettings(p,true);
                else if(slot==47){manager.resetLimits();p.sendMessage(plugin.color(plugin.prefix(p)+plugin.data().message(p,"limits-reset-msg")));gui.openSettings(p,false);}
                else changeBlock(p,slot);
            }
            case "settings-mobs"->{if(slot==45)gui.openSettings(p,false);else if(slot==49)p.closeInventory();else changeMob(p,slot);}
        }
    }
    private void adjust(Player p,String key,int slot,int minus,int plus,boolean mobs){
        int amount=switch(key){case "redstone-blocks"->10;case "redstone-pulses"->25;case "piston-moves"->5;case "check-radius"->4;case "monsters","animals"->5;case "dropped-items"->10;default->1;};
        if(slot==minus)gui.changed(p,key,-amount,mobs);else if(slot==plus)gui.changed(p,key,amount,mobs);
    }
    private void changeBlock(Player p,int s){String[] keys={"redstone-blocks","hoppers","piston-observer","redstone-pulses","piston-moves"};int[] a={19,21,23,25,39},b={28,30,32,34,41};for(int i=0;i<keys.length;i++)adjust(p,keys[i],s,a[i],b[i],false);}
    private void changeMob(Player p,int s){String[] keys={"check-radius","monsters","animals","villagers","dropped-items"};int[] a={19,21,23,25,39},b={28,30,32,34,41};for(int i=0;i<keys.length;i++)adjust(p,keys[i],s,a[i],b[i],true);}
}