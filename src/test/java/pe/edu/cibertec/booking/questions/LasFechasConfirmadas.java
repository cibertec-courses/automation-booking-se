package pe.edu.cibertec.booking.questions;

import net.serenitybdd.screenplay.Question;

import static pe.edu.cibertec.booking.userinterfaces.PaginaReserva.FECHAS_CONFIRMADAS;

public class LasFechasConfirmadas {

    public static Question<String> mostradas(){
        return  Question.about("las fechas de la estadia confirmada")
                .answeredBy(actor ->
                        FECHAS_CONFIRMADAS.resolveFor(actor).waitUntilVisible().getText());
    }

    private LasFechasConfirmadas(){}

}
