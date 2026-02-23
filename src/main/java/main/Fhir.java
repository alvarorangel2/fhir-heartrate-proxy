package main;

import org.hl7.fhir.r5.model.Observation;

import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Quantity;
import org.hl7.fhir.r5.model.Reference;
import org.hl7.fhir.r5.model.StringType;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.hl7.fhir.r5.model.Annotation;
import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.DateTimeType;
import org.hl7.fhir.r5.model.Device;
import org.hl7.fhir.r5.model.Enumerations;
import org.hl7.fhir.r5.model.IdType;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.api.MethodOutcome;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import ca.uhn.fhir.rest.gclient.TokenClientParam;


public class Fhir {
	
	public void sendData(DatosPaciente datos){
		
		 //Creamos el contexto y un cliente genérico
		 FhirContext ctx = FhirContext.forR5();
	     String serverBase = "https://hapi.fhir.org/baseR5";
	     IGenericClient cliente = ctx.newRestfulGenericClient(serverBase);
	     
	   //Construimos un bundle para realizar la busqueda del dispositivo en la base de datos FHIR.
	     String idDispositivo = datos.getIdDisp();
	     Bundle resultadosDispositivo = (Bundle) cliente.search().forResource(Device.class)
	             .where(new TokenClientParam("identifier").exactly().code(idDispositivo))
	             .prettyPrint()
	             .execute();
	           
	     Device dispositivo;
	     String referenciaDispositivo;
	     
	     //Construimos un bundle para realizar la busqueda del paciente en la base de datos FHIR.
	     String idPaciente = datos.getIdPac();
	     Bundle resultadosPaciente = (Bundle) cliente.search().forResource(Patient.class)
	    		 .where(new TokenClientParam("identifier").exactly().code(idPaciente))
	    		 .prettyPrint()
	    		 .execute();

	     Patient paciente;
	     String referenciaPaciente;
	     
	     if (resultadosDispositivo.hasEntry()) {
	            System.out.println("Dispositivo existente en la base de datos del servidor FHIR");
	            dispositivo = (Device) resultadosDispositivo.getEntryFirstRep().getResource();
	            referenciaDispositivo = dispositivo.getIdPart();
	            System.out.println("El ID asociado es: " + dispositivo.getId());
	        } else {
	            System.out.println("No se ha encontrado ningun dispositivo con los parametros buscados");
	            System.out.println("Se va a proceder a la creacion de uno nuevo");  
	            dispositivo = new Device();
	            dispositivo.addIdentifier().setValue(idDispositivo);
	            // Establecer otros atributos del dispositivo según sea necesario
	            MethodOutcome resultadoDispositivo = cliente.create().resource(dispositivo).execute();
	            referenciaDispositivo = resultadoDispositivo.getId().getIdPart();
	            System.out.println("Recurso creado con ID: " + resultadoDispositivo.getId().getValueAsString());
	        }
	     
	     if (resultadosPaciente.hasEntry()) {
	    	 System.out.println("Paciente existente en la base de datos del servidor FHIR");
	            // El recurso Patient existe, obtener la referencia
	            paciente = (Patient) resultadosPaciente.getEntryFirstRep().getResource();
	            referenciaPaciente = paciente.getIdPart();
	            System.out.println("El ID asociado es: " + paciente.getId());


	        } else {
	            // El recurso Patient no existe, crear uno nuevo con el peso y la estatura.
	        	System.out.println("No se ha encontrado ningun paciente que coincida con los datos obtenidos");
	        	System.out.println("Se va a proceder a la creacion de uno nuevo");
	            paciente = new Patient();
	            paciente.addIdentifier().setValue(idPaciente);
	            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
	            
	            try {
	                // Convierte la cadena de texto a un objeto Date
	                Date birthDate = dateFormat.parse(datos.getFechaNac());
	                paciente.setBirthDate(birthDate);
	            } catch (ParseException e) {
	                e.printStackTrace();
	            }
	            
	            // Establecer otros atributos del paciente según sea necesario
	            
	            //Ejecutamos la sentencia para crear el recurso del nuevo paciente
	            MethodOutcome resultadoPaciente = cliente.create().resource(paciente).execute();
	            referenciaPaciente = resultadoPaciente.getId().getIdPart();
	    		System.out.println("Recurso Paciente creado con ID: " + resultadoPaciente.getId().getValueAsString());
	    		
	   	     
	   	     	// Observacion del Peso
	   	     	Observation obsPeso = new Observation();
	   	     	obsPeso.setStatus(Enumerations.ObservationStatus.FINAL);
	   	     	obsPeso.getCode().addCoding().setSystem("http://loinc.org").setCode("29463-7").setDisplay("Body Weight");
	   	     	obsPeso.setValue(new Quantity().setValue(datos.getPeso()).setUnit("kg"));
	   	     	obsPeso.setSubject(new Reference("Patient/" + referenciaPaciente));
	   	     	MethodOutcome resultadoObsPeso = cliente.create().resource(obsPeso).execute();
	   	     	System.out.println("Observacion de peso creada con ID: " + resultadoObsPeso.getId().getValueAsString());

	   	     	// Crear observación de estatura
	   	     	Observation obsEstatura = new Observation();
	   	     	obsEstatura.setStatus(Enumerations.ObservationStatus.FINAL);
	   	     	obsEstatura.getCode().addCoding().setSystem("http://loinc.org").setCode("8302-2").setDisplay("Body Height");
	   	     	obsEstatura.setValue(new Quantity().setValue(datos.getEstatura()).setUnit("cm"));
	            obsEstatura.setSubject(new Reference("Patient/" + referenciaPaciente));
	            MethodOutcome resultadoObsEstatura = cliente.create().resource(obsEstatura).execute();
	            System.out.println("Observacion de estatura creada con ID: " + resultadoObsEstatura.getId().getValueAsString());
	    		
	        }
	     
	     //Observacion de la medida de frecuencia cardiaca
	     Observation observation = new Observation();
	     observation.setStatus(Enumerations.ObservationStatus.FINAL);
	     observation.getCode().addCoding().setSystem("http://loinc.org").setCode("8867-4").setDisplay("Heart Rate");
	     
	     if (datos.getModo().equals("M")) {
	    	  observation.setValue(new Quantity().setValue(datos.getFrecMedia()).setUnit("beats/min"));
	    	  
	    	  observation.addNote().setText("La duración de la medición fue de " + datos.getTiempoMedicion() + " segundos");  
	     }
	     else {
	    	 observation.addNote().setText("La medición fue realizada pulso a pulso");  
	    	 String[] valores = datos.getFrecInst().split(" ");
	         for (String valor : valores) {
	             Observation.ObservationComponentComponent component = new Observation.ObservationComponentComponent();
	             component.setValue(new Quantity().setValue(Double.parseDouble(valor)).setUnit("beats/min"));
	             observation.addComponent(component);
	         }
	     }
	     
	     
	     try {
	    	// Crear un SimpleDateFormat con el patrón que coincide con la fecha proporcionada
	         SimpleDateFormat inputDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	         Date effectiveDate = inputDateFormat.parse(datos.getFechaMedicion());
	            
	            // Formatear la fecha a ISO 8601
	         SimpleDateFormat outputDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
	         String formattedDate = outputDateFormat.format(effectiveDate);
             observation.setEffective(new DateTimeType(effectiveDate));
         } catch (ParseException e) {
             e.printStackTrace();
         }	 
	     observation.setSubject(new Reference("Patient/" + referenciaPaciente)); // Establecer la referencia al paciente
	     observation.setDevice(new Reference("Device/" + referenciaDispositivo)); //Establecer la referencia al dispositivo
	     
	     //Ejecutamos la sentencia para crear la observacion en relacion al paciente
	     MethodOutcome resultadoObservacion =  cliente.create().resource(observation).execute();
	     String referenciaObservacion = resultadoObservacion.getId().getValueAsString();
	     System.out.println("Observacion de frecuencia cardiaca creada con ID: " + referenciaObservacion);
	     
	 }
	    
		
}