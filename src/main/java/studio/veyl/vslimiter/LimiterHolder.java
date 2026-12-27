package studio.veyl.vslimiter;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
public final class LimiterHolder implements InventoryHolder {
    private final String page;
    public LimiterHolder(String page){this.page=page;}
    public String page(){return page;}
    @Override public Inventory getInventory(){return null;}
}