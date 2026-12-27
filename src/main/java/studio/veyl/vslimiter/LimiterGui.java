package studio.veyl.vslimiter;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.*;

public final class LimiterGui {
    private final VSLimiterPlugin plugin; private final LimiterManager manager; private final DataStore data;
    private final LegacyComponentSerializer legacy=LegacyComponentSerializer.legacyAmpersand();
    public LimiterGui(VSLimiterPlugin p,LimiterManager m,DataStore d){plugin=p;manager=m;data=d;}
    private Component c(String s){return legacy.deserialize(s);}
    private Inventory create(Player p,String page,int rows,String title){return Bukkit.createInventory(new LimiterHolder(page),rows*9,c(title));}
    private void item(Inventory inv,int slot,String material,String name,String... lore){
        String configured=plugin.getConfig().getString("gui.materials."+material.toLowerCase(Locale.ROOT),material);
        Material mat=Material.matchMaterial(configured);if(mat==null)mat=Material.STONE;
        ItemStack stack=new ItemStack(mat);ItemMeta meta=stack.getItemMeta();meta.displayName(c(name));
        if(lore.length>0){List<Component> ls=new ArrayList<>();for(String line:lore)ls.add(c(line));meta.lore(ls);}
        stack.setItemMeta(meta);inv.setItem(slot,stack);
    }
    private String msg(Player p,String k){return data.message(p,k);}
    public void openLanguage(Player p){
        Inventory inv=create(p,"language",5,"&3&lVSLimiter &8» &fLanguage");
        String[] codes={"cz","en","sk","de","pl"};int[] slots={10,12,14,16,22};String[] names={"Čeština","English","Slovenčina","Deutsch","Polski"};
        for(int i=0;i<codes.length;i++)item(inv,slots[i],"PAPER","&b"+names[i],"&7"+(data.language(p).equals(codes[i])?"&aSelected":"&eClick to select"));
        item(inv,27,"ARROW",msg(p,"back"));item(inv,35,"BARRIER",msg(p,"close"));p.openInventory(inv);
    }
    public void openMain(Player p){
        Inventory inv=create(p,"main",5,"&3&lVSLimiter &8» &fControl Panel");
        item(inv,4,"NETHER_STAR","&b&lVSLimiter","&7Redstone, entity and item protection");
        item(inv,12,"COMPASS",msg(p,"scan"),msg(p,"scan-lore"));
        item(inv,14,"COMPARATOR",msg(p,"settings"),msg(p,"settings-lore"));
        item(inv,16,"BOOK",msg(p,"stats"),msg(p,"stats-lore"));
        item(inv,22,"PAPER",msg(p,"language"),msg(p,"language-lore"));
        item(inv,34,"LAVA_BUCKET",msg(p,"clear-items"),"&7Remove nearby dropped items");
        item(inv,40,"BARRIER",msg(p,"close"));p.openInventory(inv);
    }
    public void openScan(Player p){
        Inventory inv=create(p,"scan",5,"&3&lVSLimiter &8» &fArea Scan");
        Location l=p.getLocation();String chunk=l.getWorld().getName()+":"+l.getChunk().getX()+","+l.getChunk().getZ();
        item(inv,4,"MAP","&b&lArea Scan","&7Chunk: &f"+chunk,"&7Radius: &f"+manager.limit("check-radius"));
        int[] blocks=manager.countChunkBlocks(l.getBlock());
        double r=manager.limit("check-radius");
        int monsters=manager.nearbyCount(p,r,Monster.class),animals=manager.nearbyCount(p,r,Animals.class);
        int villagers=manager.nearbyCount(p,r,Villager.class),drops=manager.nearbyCount(p,r,Item.class);
        scanItem(inv,10,"REDSTONE",msg(p,"redstone-chunk"),blocks[0],manager.limit("redstone-blocks"));
        scanItem(inv,11,"HOPPER",msg(p,"hoppers-chunk"),blocks[1],manager.limit("hoppers"));
        scanItem(inv,12,"OBSERVER",msg(p,"pistons-chunk"),blocks[2],manager.limit("piston-observer"));
        scanItem(inv,14,"ZOMBIE_HEAD",msg(p,"monsters"),monsters,manager.limit("monsters"));
        scanItem(inv,15,"WHEAT",msg(p,"animals"),animals,manager.limit("animals"));
        scanItem(inv,16,"EMERALD",msg(p,"villagers"),villagers,manager.limit("villagers"));
        scanItem(inv,22,"CHEST",msg(p,"items"),drops,manager.limit("dropped-items"));
        item(inv,30,"COMPASS",msg(p,"refresh"));item(inv,32,"LAVA_BUCKET",msg(p,"clear-items"));
        item(inv,36,"ARROW",msg(p,"back"));item(inv,40,"BARRIER",msg(p,"close"));p.openInventory(inv);
    }
    private void scanItem(Inventory inv,int slot,String mat,String name,int current,int max){item(inv,slot,mat,name,"&7Current: &f"+current+"&7/&f"+max,"&7Status: "+status(current,max));}
    private String status(int n,int max){return n>max?"&cOVER LIMIT":n>max*.75?"&eNEAR LIMIT":"&aOK";}
    public void openStats(Player p){
        Inventory inv=create(p,"stats",4,"&3&lVSLimiter &8» &fStatistics");item(inv,4,"BOOK","&b&lStatistics");
        String[][] rows={{"blocked-hoppers","blocked-hoppers","HOPPER"},{"blocked-redstone","blocked-redstone","REDSTONE"},{"blocked-piston-place","blocked-piston-place","OBSERVER"},{"piston-cancels","piston-cancels","PISTON"},{"redstone-warnings","redstone-warnings","REDSTONE_TORCH"},{"monster-blocked","monster-blocked","ZOMBIE_HEAD"},{"animal-blocked","animal-blocked","WHEAT"},{"villager-blocked","villager-blocked","EMERALD"},{"item-blocked","item-blocked","CHEST"}};
        int[] slots={10,11,12,14,15,19,20,21,22};
        for(int i=0;i<rows.length;i++)item(inv,slots[i],rows[i][2],msg(p,rows[i][1]),msg(p,"total").replace("{value}",String.valueOf(manager.stat(rows[i][0]))));
        item(inv,31,"LAVA_BUCKET",msg(p,"reset-stats"));item(inv,27,"ARROW",msg(p,"back"));item(inv,35,"BARRIER",msg(p,"close"));p.openInventory(inv);
    }
    public void openSettings(Player p,boolean mobs){
        String page=mobs?"settings-mobs":"settings-blocks";Inventory inv=create(p,page,6,"&3&lVSLimiter &8» &f"+(mobs?"Mob Limits":"Block Limits"));
        if(!mobs){
            setting(p,inv,10,"REDSTONE","redstone-blocks","redstone-chunk");setting(p,inv,12,"HOPPER","hoppers","hoppers-chunk");setting(p,inv,14,"OBSERVER","piston-observer","pistons-chunk");setting(p,inv,16,"REDSTONE_TORCH","redstone-pulses","redstone-pulses");setting(p,inv,31,"PISTON","piston-moves","piston-moves");
            adjust(inv,19,28,10);adjust(inv,21,30,1);adjust(inv,23,32,1);adjust(inv,25,34,25);adjust(inv,39,41,5);
            item(inv,45,"ARROW",msg(p,"back"));item(inv,49,"BARRIER",msg(p,"close"));item(inv,53,"ARROW",msg(p,"next"));item(inv,47,"LAVA_BUCKET",msg(p,"reset-limits"));
        }else{
            setting(p,inv,10,"COMPASS","check-radius","check-radius");setting(p,inv,12,"ZOMBIE_HEAD","monsters","monsters-near");setting(p,inv,14,"WHEAT","animals","animals-near");setting(p,inv,16,"EMERALD","villagers","villagers-near");setting(p,inv,31,"CHEST","dropped-items","items-ground");
            adjust(inv,19,28,4);adjust(inv,21,30,5);adjust(inv,23,32,5);adjust(inv,25,34,1);adjust(inv,39,41,10);
            item(inv,45,"ARROW",msg(p,"prev"));item(inv,49,"BARRIER",msg(p,"close"));
        }p.openInventory(inv);
    }
    private void setting(Player p,Inventory inv,int slot,String material,String key,String text){item(inv,slot,material,msg(p,text),"&7"+key,"&fCurrent: &a"+manager.limit(key));}
    private void adjust(Inventory inv,int minus,int plus,int amount){item(inv,minus,"RED_DYE","&c-"+amount);item(inv,plus,"LIME_DYE","&a+"+amount);}
    public void changed(Player p,String key,int delta,boolean mobs){manager.setLimit(key,manager.limit(key)+delta);openSettings(p,mobs);}
    public void clearItems(Player p){int n=manager.clearItems(p);p.sendMessage(plugin.color(plugin.prefix(p)+msg(p,"items-cleared").replace("{count}",String.valueOf(n))));}
}