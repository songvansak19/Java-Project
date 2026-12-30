package com.arena.ui;

import com.arena.model.Character;
import com.arena.service.ItemService;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

// Side buttons: each one shows its own page
public class MenuView extends BorderPane {
    public MenuView(ItemService shop, Character hero) {
        getStyleClass().add("shop");

        Button shopButton = navButton("SHOP");
        Button bagButton = navButton("BAG");
        shopButton.setOnAction(e -> setCenter(new ShopView(shop, hero)));
        bagButton.setOnAction(e -> setCenter(new InventoryView(shop, hero)));

        VBox sideBar = new VBox(12, shopButton, bagButton);
        sideBar.setStyle("-fx-padding: 15 10;");
        setLeft(sideBar);
        setCenter(new ShopView(shop, hero));
    }

    private Button navButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("nav-button");
        button.setPrefSize(80, 70);
        return button;
    }
}