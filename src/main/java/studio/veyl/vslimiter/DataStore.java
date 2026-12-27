package studio.veyl.vslimiter;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import java.io.File;
import java.io.IOException;

public final class DataStore {
    private final VSLimiterPlugin plugin;
    private final File dataFile, messagesFile;
    private YamlConfiguration data, messages;
    public DataStore(VSLimiterPlugin plugin) {
        this.plugin=plugin; dataFile=new File(plugin.getDataFolder(),"data.yml");
        messagesFile=new File(plugin.getDataFolder(),"messages.yml");
    }
    public void load() {
        if (!dataFile.exists()) try { plugin.getDataFolder().mkdirs(); dataFile.createNewFile(); }
        catch(IOException e){plugin.getLogger().severe(e.getMessage());}
        data=YamlConfiguration.loadConfiguration(dataFile); reloadMessages(); ensureDefaults();
    }
    public void reloadMessages(){ messages=YamlConfiguration.loadConfiguration(messagesFile); }
    public void save(){ try { if(data!=null)data.save(dataFile); } catch(IOException e){plugin.getLogger().severe("Could not save data.yml: "+e.getMessage());} }
    public String language(Player p){return data.getString("players."+p.getUniqueId()+".language",plugin.getConfig().getString("general.default-language","en"));}
    public void language(Player p,String lang){data.set("players."+p.getUniqueId()+".language",lang);save();}
    public String message(Player p,String key){return message(language(p),key);}
    public String message(String lang,String key){
        String value=messages.getString("languages."+lang+"."+key);
        if(value==null)value=messages.getString("languages.en."+key,key);
        return value;
    }
    public int limit(String key){return data.getInt("limits."+key,plugin.getConfig().getInt("limits."+key+".default"));}
    public void limit(String key,int value){data.set("limits."+key,Math.max(plugin.getConfig().getInt("limits."+key+".minimum",1),value));}
    public void resetLimits(){for(String key:plugin.getConfig().getConfigurationSection("limits").getKeys(false))data.set("limits."+key,null);}
    public long stat(String key){return data.getLong("statistics."+key,0);}
    public void increment(String key){data.set("statistics."+key,stat(key)+1);}
    public void resetStats(){data.set("statistics",null);}
    public void ensureDefaults(){
        for(String key:plugin.getConfig().getConfigurationSection("limits").getKeys(false)){
            String path="limits."+key;
            if(!data.contains(path))data.set(path,plugin.getConfig().getInt(path+".default"));
            data.set(path,Math.max(plugin.getConfig().getInt(path+".minimum",1),data.getInt(path)));
        }
    }
}