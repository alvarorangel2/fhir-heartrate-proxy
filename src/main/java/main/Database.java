package main;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Date;

public class Database {
	
	public void persistir(DatosPaciente datos) {
		
		//Datos de conexion y sentencias SQL
		
		String url = "jdbc:mysql://localhost:3306/mydatabase";
		String user = "root";
		String password = "ZdtLG37m!";
		
		String sqlPacienteExistente = "SELECT * FROM pacientes WHERE idPaciente = ?";
		
		String sqlPacientes = "INSERT INTO pacientes (idPaciente, idDispositivo, peso_kg, altura_cm, fecha_nacimiento) "
				+ "VALUES (?, ?, ?, ?, ?);";
		String sqlFrecuenciaMedia = "INSERT INTO frecuencia (idPaciente, fecha, frec_media, tiempo_medicion, modo)"
				+ "VALUES (?, ?, ?, ?, ?);";
		String sqlFrecuenciaInstantanea = "INSERT INTO frecuencia (idPaciente, fecha, frec_instantanea, modo)"
				+ "VALUES (?, ?, ?, ?);";
		
		//
		
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			Connection conn = DriverManager.getConnection(url, user, password);
			
			PreparedStatement pstmtPacienteExistente = conn.prepareStatement(sqlPacienteExistente);
	        pstmtPacienteExistente.setString(1, datos.getIdPac());
	        ResultSet rs = pstmtPacienteExistente.executeQuery();
	        
	        boolean pacienteExiste = rs.next();
	        int insertadoPaciente = 0;
	        
	        if (!pacienteExiste) {
			
			PreparedStatement pstmtPacientes = conn.prepareStatement(sqlPacientes);

			//Introduzco los datos del paciente en la sentencia SQL correspondiente
			
			pstmtPacientes.setString(1, datos.getIdPac());
			pstmtPacientes.setString(2, datos.getIdDisp());
			pstmtPacientes.setInt(3, datos.getPeso());
			pstmtPacientes.setInt(4, datos.getEstatura());
			pstmtPacientes.setString(5, datos.getFechaNac());
			
			insertadoPaciente = pstmtPacientes.executeUpdate(); //Ejecuto la sentencia y compruebo que ha sido correcto
			
			//Si el paciente se ha guardado en la base de datos imprimo el mensaje.
			if (insertadoPaciente > 0) 
				System.out.println("Los datos del nuevo paciente han sido correctamente guardados en la base de datos");
			
	        }	
			//Si el paciente se ha insertado o ya existia en la base de datos, guardamos los datos de la medicion.
			if (insertadoPaciente > 0 || pacienteExiste) {
				PreparedStatement pstmtFrecuencia = (datos.getModo().equals("M")) ? conn.prepareStatement(sqlFrecuenciaMedia) 
						: conn.prepareStatement(sqlFrecuenciaInstantanea);
	
				
				
				pstmtFrecuencia.setString(1, datos.getIdPac());		//Introduzco los datos que van siempre en los datos de la frecuencia
			    pstmtFrecuencia.setString(2, datos.getFechaMedicion());
			            
			    if (datos.getModo().equals("M")) {					//Dependiendo del modo, introduzco los datos correspondientes
			    	pstmtFrecuencia.setInt(3, datos.getFrecMedia());//que se han recogido.
			        pstmtFrecuencia.setInt(4, datos.getTiempoMedicion());
			        pstmtFrecuencia.setString(5, datos.getModo());
			    } else {
			        pstmtFrecuencia.setString(3, datos.getFrecInst());
			        pstmtFrecuencia.setString(4, datos.getModo());
			    }
			    
			    int insertadoFrecuencia = pstmtFrecuencia.executeUpdate();//Envio los datos correspondiente a la frecuencia y el modo.
			    
			    //Compruebo que ha ido correcto
			    if (insertadoFrecuencia > 0)
			    	System.out.println("Los datos de la nueva medicion de frecuencia cardiaca han sido correctamente guardados en la base de datos");
			    
				}
			
			}
			catch (Exception ex){
			  System.out.println(ex);
			}
	}

}

