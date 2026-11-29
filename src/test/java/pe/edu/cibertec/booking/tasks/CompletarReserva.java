package pe.edu.cibertec.booking.tasks;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Click;
import net.serenitybdd.screenplay.waits.WaitUntil;
import pe.edu.cibertec.booking.models.Huesped;
import pe.edu.cibertec.booking.utils.ClavesMemoria;

import java.time.Duration;

import static net.serenitybdd.screenplay.Tasks.instrumented;
import static net.serenitybdd.screenplay.matchers.WebElementStateMatchers.isVisible;
import static pe.edu.cibertec.booking.interactions.EscribirSiHayValor.en;
import static pe.edu.cibertec.booking.userinterfaces.PaginaReserva.*;

public class CompletarReserva implements Task{

    private final Huesped huesped;

    public CompletarReserva(Huesped huesped) {
        this.huesped = huesped;
    }

    public static CompletarReserva conLosDatos(Huesped huesped){
        return instrumented(CompletarReserva.class, huesped);
    }


    @Override
    @Step("{0} completa la reserva con los datos: #huesped")
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(
                Click.on(BOTON_INICIAR_RESERVA),
                WaitUntil.the(NOMBRE, isVisible()).forNoMoreThan(Duration.ofSeconds(15)),
                en(NOMBRE, huesped.nombre()),
                en(APELLIDO, huesped.apellido()),
                en(CORREO, huesped.correo()),
                en(TELEFONO, huesped.telefono()),
                Click.on(BOTON_CONFIRMAR_RESERVA)
        );

        actor.remember(ClavesMemoria.HUESPED, huesped);

    }
}
