package com.mycompany.calculadora3;

import javax.swing.*;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;

import java.util.List;
import java.util.ArrayList;
import java.util.Stack;


public class Calculadora3 extends JFrame {

    private JTextField txtOperacion;
    private JTextField txtResultado;

    public Calculadora3() {
        setTitle("Calculadora3");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtOperacion = new JTextField();
        txtResultado = new JTextField();
        txtOperacion.setEditable(false);
        txtResultado.setEditable(false);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 4;
        add(txtOperacion, gbc);
        gbc.gridy = 1;
        add(txtResultado, gbc);

        String[] botones = {
            "7","8","9","+",
            "4","5","6","-",
            "1","2","3","*",
            "0",".","=","/",
            "(" ,")","C"
        };

        int x = 0, y = 2;
        gbc.gridwidth = 1;

        for (String texto : botones) {
            JButton btn = new JButton(texto);
            btn.setName(texto);
            btn.addActionListener(e -> manejarBoton(texto));

            gbc.gridx = x;
            gbc.gridy = y;
            add(btn, gbc);

            x++;
            if (x == 4) {
                x = 0;
                y++;
            }
        }

        pack();
        setLocationRelativeTo(null);
    }

    private void manejarBoton(String t) {
        switch (t) {
            case "=":
                try {
                    double res = calcular(txtOperacion.getText());
                    txtResultado.setText(String.valueOf(res));
                } catch (Exception e) {
                    txtResultado.setText("Error");
                }
                break;
            case "C":
                txtOperacion.setText("");
                txtResultado.setText("");
                break;
            default:
                txtOperacion.setText(txtOperacion.getText() + t);
        }
    }


    private double calcular(String expr) {
        List<String> tokens = separar(expr);
        List<String> rpn = aPostfija(tokens);
        return resolverPostfija(rpn);
    }

    private List<String> separar(String expr) {
        List<String> tokens = new ArrayList<>();
        StringBuilder num = new StringBuilder();

        for (char c : expr.toCharArray()) {
            if (Character.isDigit(c) || c == '.') {
                num.append(c);
            } else {
                if (num.length() > 0) {
                    tokens.add(num.toString());
                    num.setLength(0);
                }
                tokens.add(String.valueOf(c));
            }
        }
        if (num.length() > 0) tokens.add(num.toString());
        return tokens;
    }

    private int prioridad(String op) {
        if (op.equals("+") || op.equals("-")) return 1;
        if (op.equals("*") || op.equals("/")) return 2;
        return 0;
    }

    private List<String> aPostfija(List<String> tokens) {
        List<String> salida = new ArrayList<>();
        Stack<String> ops = new Stack<>();

        for (String t : tokens) {
            if (t.matches("\\d+(\\.\\d+)?")) {
                salida.add(t);
            } else if ("+-*/".contains(t)) {
                while (!ops.isEmpty() && prioridad(ops.peek()) >= prioridad(t)) {
                    salida.add(ops.pop());
                }
                ops.push(t);
            } else if (t.equals("(")) {
                ops.push(t);
            } else if (t.equals(")")) {
                while (!ops.peek().equals("(")) {
                    salida.add(ops.pop());
                }
                ops.pop();
            }
        }
        while (!ops.isEmpty()) salida.add(ops.pop());
        return salida;
    }

    private double resolverPostfija(List<String> rpn) {
        Stack<Double> pila = new Stack<>();
        for (String t : rpn) {
            if (t.matches("\\d+(\\.\\d+)?")) {
                pila.push(Double.parseDouble(t));
            } else {
                double b = pila.pop();
                double a = pila.pop();
                switch (t) {
                    case "+": pila.push(a + b); break;
                    case "-": pila.push(a - b); break;
                    case "*": pila.push(a * b); break;
                    case "/": pila.push(a / b); break;
                }
            }
        }
        return pila.pop();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculadora3().setVisible(true));
    }
}
