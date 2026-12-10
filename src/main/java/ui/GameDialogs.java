package ui;

import domain.PromotionChooser;

import java.awt.Component;

interface GameDialogs {
    boolean confirmResignation(Component parent);

    boolean acceptDraw(Component parent);

    PromotionChooser promotionChooser(Component parent);
}
