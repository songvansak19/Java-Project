package com.arena;

import com.arena.model.Item;
import com.arena.model.Warrior;
import com.arena.service.ItemService;
import com.arena.ui.ShopView;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.arena.ui.MenuView;

// Temporary: opens only the shop
public class ShopTest {
    public static void main(String[] args) {
        Platform.startup(() -> {
            ItemService shop = new ItemService();
            shop.addItem(new Item("S1", "Iron Sword", "Sword", 30, 5));
            shop.addItem(new Item("R1", "Power Ring", "Ring", 50, 8));

            Stage stage = new Stage();
            stage.setTitle("Shop Test");
            Scene scene = new Scene(new MenuView(shop, new Warrior("Test", "setha")), 720, 600);
            scene.getStylesheets().add(ShopTest.class.getResource("/style.css").toExternalForm());
            stage.setScene(scene);
            stage.show();
        });
    }
}