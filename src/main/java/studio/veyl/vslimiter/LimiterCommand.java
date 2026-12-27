package studio.veyl.vslimiter;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import java.util.*;

public final class LimiterCommand implements CommandExecutor,TabCompleter {
    private final VSLimiterPlugin plugin;private final LimiterManager manager;private final LimiterGui gui;private final DataStore data;
    private static final List<String> LIMITS=List.of("redstone","hoppers","pistons","pulses","pistonmoves","radius","monsters","animals","villagers","items");
    public LimiterCommand(VSLimiterPlugin p,LimiterManager m,LimiterGui g,DataStore d){plugin=p;manager=m;gui=g;data=d;}
    private String key(String input){return switch(input.toLowerCase(Locale.ROOT)){case "redstone"->"redstone-blocks";case "hoppers"->"hoppers";case "pistons"->"piston-observer";case "pulses"->"redstone-pulses";case "pistonmoves"->"piston-moves";case "radius"->"check-radius";case "monsters"->"monsters";case "animals"->"animals";case "villagers"->"villagers";case "items"->"dropped-items";default->null;};}
    @Override public boolean onCommand(CommandSender sender,Command command,String label,String[] args){
        if(command.getName().equalsIgnoreCase("vslang")){
            if(!(sender instanceof Player p))return true;
            if(args.length==0){gui.openLanguage(p);return true;}
            String lang=args[0].equalsIgnoreCase("cs")?"cz":args[0].toLowerCase(Locale.ROOT);
            if(!List.of("cz","en","sk","de","pl").contains(lang)){p.sendMessage(plugin.color(plugin.prefix(p)+"&cUsage: /vslang cz/en/sk/de/pl"));return true;}
            data.language(p,lang);p.sendMessage(plugin.color(plugin.prefix(p)+data.message(p,"lang-changed")));return true;
        }
        if(!(sender instanceof Player p)){sender.sendMessage("This command can only be used in-game.");return true;}
        if(!manager.admin(p)){p.sendMessage(plugin.color(plugin.prefix(p)+data.message(p,"no-perm")));return true;}
        if(args.length==0){gui.openMain(p);return true;}
        switch(args[0].toLowerCase(Locale.ROOT)){
            case "gui","panel"->gui.openMain(p);
            case "lang","language"->gui.openLanguage(p);
            case "scan"->gui.openScan(p);
            case "settings"->gui.openSettings(p,false);
            case "stats"->gui.openStats(p);
            case "clearitems"->gui.clearItems(p);
            case "reset"->{manager.resetLimits();p.sendMessage(plugin.color(plugin.prefix(p)+data.message(p,"limits-reset-msg")));}
            case "resetstats"->{manager.resetStats();p.sendMessage(plugin.color(plugin.prefix(p)+data.message(p,"stats-reset-msg")));}
            case "reload"->{plugin.reloadPlugin();p.sendMessage(plugin.color(plugin.prefix(p)+"&aConfiguration reloaded."));}
            case "set"->{
                if(args.length<3){p.sendMessage(plugin.color(plugin.prefix(p)+data.message(p,"usage-set")));return true;}
                String k=key(args[1]);if(k==null){p.sendMessage(plugin.color(plugin.prefix(p)+data.message(p,"unknown-limit")));return true;}
                try{int n=Integer.parseInt(args[2]);if(n<1)throw new NumberFormatException();manager.setLimit(k,n);p.sendMessage(plugin.color(plugin.prefix(p)+"&aLimit &f"+args[1]+" &aset to &f"+n+"&a."));}
                catch(NumberFormatException ex){p.sendMessage(plugin.color(plugin.prefix(p)+"&cEnter a positive whole number."));}
            }
            default->{p.sendMessage(plugin.color(plugin.prefix(p)+"&b&lVSLIMITER\n&7/vslimiter &8- &fOpen panel\n&7/vslimiter scan\n&7/vslimiter settings\n&7/vslimiter stats\n&7/vslimiter clearitems\n&7/vslimiter reset\n&7/vslimiter resetstats\n&7/vslimiter set <limit> <number>\n&7/vslimiter reload\n&7/vslang <cz/en/sk/de/pl>"));}
        }return true;
    }
    @Override public List<String> onTabComplete(CommandSender s,Command c,String a,String[] args){
        if(c.getName().equalsIgnoreCase("vslang"))return args.length==1?filter(List.of("cz","en","sk","de","pl"),args[0]):List.of();
        if(args.length==1)return filter(List.of("gui","panel","lang","language","scan","settings","stats","clearitems","reset","resetstats","set","reload"),args[0]);
        if(args.length==2&&args[0].equalsIgnoreCase("set"))return filter(LIMITS,args[1]);return List.of();
    }
    private List<String> filter(List<String> list,String prefix){return list.stream().filter(x->x.startsWith(prefix.toLowerCase(Locale.ROOT))).toList();}
}