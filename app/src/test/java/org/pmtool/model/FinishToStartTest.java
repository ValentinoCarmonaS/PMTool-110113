package org.pmtool.model;

import java.time.LocalDate;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.pmtool.manager.GerenteProyecto;

public class FinishToStartTest {

  @Test
  void testCalcularInicioDependiente() {
    Actividad predecesora = new Actividad("1", "Predecesora", 5);
    predecesora.calcularFechasPlanificadas(LocalDate.of(2025, 4, 1));

    FinishToStart dependencia = new FinishToStart(predecesora, 2);
    LocalDate fechaInicio = dependencia.calcularInicioDependiente(3);

    Assertions.assertEquals(LocalDate.of(2025, 4, 9), fechaInicio);
  }

  @Test
  void testNoActivarActividadConPredecesoraIncompleta() {
    Actividad predecesora = new Actividad("1", "Predecesora", 5);
    Actividad actividad = new Actividad("2", "Dependiente", 3);

    actividad.setDependencia(new FinishToStart(predecesora, 0));

    Assertions.assertThrows(
        IllegalStateException.class,
        () -> {
          actividad.activar();
        });
  }     

  @Test
  void testPlanificarProyecto() {
    // Crear el proyecto y las actividades
    GerenteProyecto gerenteProyecto = new GerenteProyecto();
    Proyecto proyecto = new Proyecto("Proyecto Ejemplo", 500, 100000);
    LocalDate fechaInicioProyecto = LocalDate.of(2025, 9, 1);

    Actividad planificacion =
        gerenteProyecto.crearActividad(proyecto, "Planificación del proyecto", 0);
    Actividad definicionReq =
        gerenteProyecto.crearSubActividad(planificacion, "Definir requisitos", 3);
    Actividad disenoUI = gerenteProyecto.crearSubActividad(planificacion, "Diseñar la UI/UX", 2);

    Actividad desarrollo = gerenteProyecto.crearActividad(proyecto, "Desarrollo", 0);
    Actividad implementacion =
        gerenteProyecto.crearSubActividad(desarrollo, "Implementar funcionalidad", 5);
    Actividad entorno =
        gerenteProyecto.crearSubActividad(desarrollo, "Preparar entorno de despliegue", 2);

    Actividad cierre = gerenteProyecto.crearActividad(proyecto, "Cierre del proyecto", 0);
    Actividad despliegue = gerenteProyecto.crearSubActividad(cierre, "Desplegar aplicación", 1);
    Actividad capacitacion = gerenteProyecto.crearSubActividad(cierre, "Capacitar a usuarios", 2);

    // Configurar las dependencias
    gerenteProyecto.configurarDependencia(
        disenoUI, definicionReq, 0); // Diseño depende de Definir requisitos
    gerenteProyecto.configurarDependencia(
        implementacion, disenoUI, 0); // Implementación depende de Diseño
    gerenteProyecto.configurarDependencia(
        entorno, definicionReq, 2); // Entorno depende de Definir requisitos con 2 días de retraso
    gerenteProyecto.configurarDependencia(despliegue, entorno, 0); // Despliegue depende de Entorno
    gerenteProyecto.configurarDependencia(
        capacitacion, despliegue, -1); // Capacitación depende de Despliegue con 1 día de adelanto

    // Planificar el proyecto
    gerenteProyecto.planificarProyecto(proyecto, fechaInicioProyecto);

    // Verificar las fechas planificadas
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 1), planificacion.getFechaInicioPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 7), planificacion.getFechaFinPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 1), definicionReq.getFechaInicioPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 4), definicionReq.getFechaFinPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 5), disenoUI.getFechaInicioPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 7), disenoUI.getFechaFinPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 7), desarrollo.getFechaInicioPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 13), desarrollo.getFechaFinPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 8), implementacion.getFechaInicioPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 13), implementacion.getFechaFinPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 7), entorno.getFechaInicioPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 9), entorno.getFechaFinPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 10), cierre.getFechaInicioPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 13), cierre.getFechaFinPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 10), despliegue.getFechaInicioPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 11), despliegue.getFechaFinPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 11), capacitacion.getFechaInicioPlanificada());
    Assertions.assertEquals(
        LocalDate.of(2025, 9, 13), capacitacion.getFechaFinPlanificada());
  }
}
