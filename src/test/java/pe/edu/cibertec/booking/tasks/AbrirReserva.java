package pe.edu.cibertec.booking.tasks;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.model.environment.EnvironmentSpecificConfiguration;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Open;
import net.serenitybdd.screenplay.waits.WaitUntil;
import net.thucydides.model.environment.SystemEnvironmentVariables;
import pe.edu.cibertec.booking.models.Estadia;
import pe.edu.cibertec.booking.models.Habitacion;
import pe.edu.cibertec.booking.utils.ClavesMemoria;

import java.time.Duration;

import static net.serenitybdd.screenplay.Tasks.instrumented;
import static net.serenitybdd.screenplay.matchers.WebElementStateMatchers.isVisible;
import static pe.edu.cibertec.booking.userinterfaces.PaginaReserva.BOTON_INICIAR_RESERVA;

public class AbrirReserva implements Task {

    public final Habitacion habitacion;
    public final Estadia estadia;

    public AbrirReserva(Habitacion habitacion, Estadia estadia) {
        this.habitacion = habitacion;
        this.estadia = estadia;
    }

    public static HabitacionElegida deLaHbaitacion(Habitacion habitacion) {
        return new HabitacionElegida(habitacion);
    }


    @Override
    @Step("{0} abre la reserva de la habitacion #habitacion #estadia")
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(
                Open.url(urlDeReserva()),
                WaitUntil.the(BOTON_INICIAR_RESERVA, isVisible()).forNoMoreThan(Duration.ofSeconds(15)));

        actor.remember(ClavesMemoria.HABITACION, habitacion);
        actor.remember(ClavesMemoria.ESTADIA, estadia);

    }

    private String urlDeReserva() {
        String paginaReserva = EnvironmentSpecificConfiguration
                .from(SystemEnvironmentVariables.currentEnvironmentVariables())
                .getProperty("reservation.page");
        return paginaReserva + "/" + habitacion.id()
                +"?checkin=" + estadia.checkin()
                +"&checkout=" + estadia.checkout();
    }

    public static class HabitacionElegida {
        private final Habitacion habitacion;

        private HabitacionElegida(Habitacion habitacion) {
            this.habitacion = habitacion;
        }

        public AbrirReserva porNoches(int noches) {
            return instrumented(AbrirReserva.class, habitacion, Estadia.aleatoriaDe(noches));
        }


    }

}
