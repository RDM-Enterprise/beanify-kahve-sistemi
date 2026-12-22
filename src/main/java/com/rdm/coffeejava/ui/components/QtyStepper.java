package com.rdm.coffeejava.ui.components;

import com.rdm.coffeejava.ui.Theme;
import com.rdm.coffeejava.ui.UI;

import javax.swing.*;
import java.awt.*;
import java.util.function.IntConsumer;

/** − adet + kontrolü. */
public class QtyStepper extends JPanel {
    public QtyStepper(int value, IntConsumer onChange) {
        super(new FlowLayout(FlowLayout.LEFT, 4, 0));
        setOpaque(false);
        JButton minus = UI.small("−");
        JButton plus = UI.small("+");
        JLabel v = UI.label(String.valueOf(value), 13, Font.BOLD, Theme.TEXT);
        v.setHorizontalAlignment(SwingConstants.CENTER);
        v.setPreferredSize(new Dimension(22, 22));
        minus.setEnabled(value > 1);
        minus.addActionListener(e -> onChange.accept(value - 1));
        plus.addActionListener(e -> onChange.accept(value + 1));
        add(minus);
        add(v);
        add(plus);
    }
}
