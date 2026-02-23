package main;

import java.io.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.text.SimpleDateFormat;
import java.text.ParseException;


public class DatosPaciente {
    private String idDisp;
    private String idPac;
    private int peso;
    private int estatura;
    private String fechaNac;
    private String fechaMedicion;
    private int frecMedia;
    private String frecInst;
    private int tiempoMedicion;
    private String modo;

    public DatosPaciente(String idDisp, String idPac, int peso, int estatura, String fechaNac, String fechaMedicion, int frecMedia, String frecInst, int tiempoMedicion, String modo) {
        this.idDisp = idDisp;
        this.idPac = idPac;
        this.peso = peso;
        this.estatura = estatura;
        this.fechaNac = fechaNac;
        this.fechaMedicion = fechaMedicion;
        this.frecMedia = frecMedia;
        this.frecInst = frecInst;
        this.tiempoMedicion = tiempoMedicion;
        this.modo = modo;
    }


    public static List<DatosPaciente> obtener(String archivo) {
        List<DatosPaciente> listaDatosPaciente = new ArrayList<>();

        try (FileReader fr = new FileReader("D:/" + archivo + ".txt")) {
            BufferedReader br = new BufferedReader(fr);
            String linea;

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            while ((linea = br.readLine()) != null) {
            	linea = linea.trim();
                String[] campos = linea.split(",");
            
                
                Date fechaActual = new Date();
                String fechaMedicion = dateFormat.format(fechaActual);


                if (campos.length == 7) { // Modo frecuencia media
                    String idDisp = campos[0];
                    String idPac = campos[1].trim();
                    int peso = Integer.parseInt(campos[2].trim());
                    int estatura = Integer.parseInt(campos[3].trim());
                    String fechaNac = campos[4].trim();
                    int frecMedia = Integer.parseInt(campos[5].trim());
                    int tiempoMedicion = Integer.parseInt(campos[6].trim());
                    listaDatosPaciente.add(new DatosPaciente(idDisp, idPac, peso, estatura, fechaNac, fechaMedicion, frecMedia, null, tiempoMedicion, "M"));
                } else { // Modo frecuencia instantanea
                    String idDisp = campos[0];
                    String idPac = campos[1].trim();
                    int peso = Integer.parseInt(campos[2].trim());
                    int estatura = Integer.parseInt(campos[3].trim());
                    String fechaNac = campos[4].trim();
                    String frecInst = campos[5].trim();
                    listaDatosPaciente.add(new DatosPaciente(idDisp, idPac, peso, estatura, fechaNac, fechaMedicion, 0, frecInst, 0, "I"));
                }
                Thread.sleep(1000); //Evitar coincidencias de fechas.
            }
            System.out.println("Todos los datos de frecuencia cardíaca han sido obtenidos");

        } catch (Exception e) {
            e.printStackTrace();
        }

        return listaDatosPaciente;
    }
		
	
    // Getters y setters para acceder a los datos del paciente

	public String getIdDisp() {
	    return idDisp;
	}

	public String getIdPac() {
	    return idPac;
	}

	public int getPeso() {
	    return peso;
	}

	public int getEstatura() {
	    return estatura;
	}

	/*public Date getFechaNac() {
	    return fechaNac;
	}*/
	
	public String getFechaNac() {
		return fechaNac;
	}
	
	public String getFechaMedicion() {
		return fechaMedicion;
	}

	public int getFrecMedia() {
	    return frecMedia;
	}

	public String getFrecInst() {
	    return frecInst;
	}

	public int getTiempoMedicion() {
	    return tiempoMedicion;
	}

	public String getModo() {
	    return modo;
	}


}
