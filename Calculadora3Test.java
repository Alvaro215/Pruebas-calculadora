package com.mycompany.calculadora3Test;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.netbeans.jemmy.ClassReference;
import org.netbeans.jemmy.operators.JButtonOperator;
import org.netbeans.jemmy.operators.JFrameOperator;
import org.netbeans.jemmy.operators.JTextFieldOperator;

public class Calculadora3Test {

    private JFrameOperator mainFrame;

    @BeforeEach
    public void iniciar() throws Exception {
        new ClassReference("com.mycompany.calculadora3.Calculadora3").startApplication();
        mainFrame = new JFrameOperator("Calculadora3");
    }

    @AfterEach
    public void cerrar() {
        if (mainFrame != null) {
            mainFrame.dispose();
        }
    }
    private JTextFieldOperator resultado() {
        return new JTextFieldOperator(mainFrame, 1);
    }
    private void limpiar() {
        new JButtonOperator(mainFrame, "C").push();
    }

    @ParameterizedTest
    @CsvSource({
        "5, +, 2, 7.0",
        "8, -, 1, 7.0",
        "4, *, 6, 24.0",
        "4, /, 2, 2.0"
    })
    public void testOperacionesBasicas(
            String op1,
            String operador,
            String op2,
            String esperado) {
        limpiar();
        new JButtonOperator(mainFrame, op1).push();
        new JButtonOperator(mainFrame, operador).push();
        new JButtonOperator(mainFrame, op2).push();
        new JButtonOperator(mainFrame, "=").push();
        assertEquals(esperado, resultado().getText(),"Resultado incorrecto para operación básica: " + op1 + " " + operador + " " + op2);
    }

    @ParameterizedTest
    @CsvSource({
        "'5,+,3,*,5', 20.0",
        "'(,2,+,3,),*,4', 20.0"
    })
    public void testOperacionesCombinadas(
            String secuencia,
            String esperado) {

        limpiar();

        for (String b : secuencia.split(",")) {
            new JButtonOperator(mainFrame, b).push();
        }
        new JButtonOperator(mainFrame, "=").push();

        assertEquals(esperado, resultado().getText(),
                "Resultado incorrecto en operación combinada");
    }
    
    @ParameterizedTest
    @CsvSource({
        "'8,/,0', Error",
        "'(,2,+,3', Error"
    })
    public void testErrores(
            String secuencia,
            String esperado) {

        limpiar();

        for (String b : secuencia.split(",")) {
            new JButtonOperator(mainFrame, b).push();
        }
        new JButtonOperator(mainFrame, "=").push();

        assertEquals(esperado, resultado().getText(),
                "Debe mostrarse 'Error' cuando la operación es incorrecta");
    }
}
