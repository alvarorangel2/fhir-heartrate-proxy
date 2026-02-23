package main;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        boolean continuar = true;

        while (continuar) {
            System.out.println("======================================");
            System.out.println("|          MENÚ PRINCIPAL            |");
            System.out.println("======================================");
            System.out.println("| 1. Realizar simulación             |");
            System.out.println("| 2. Salir                           |");
            System.out.println("======================================");
            System.out.print("Seleccione una opción: ");

            int opcion = scan.nextInt();
            scan.nextLine();  // Consume the newline

            switch (opcion) {
                case 1:
                    System.out.print("Introduzca las medidas que desee leer: ");
                    String archivo = scan.nextLine();
                    
                    List<DatosPaciente> listaDatos = DatosPaciente.obtener(archivo);
                    Integer cont = 1;
                    
                    for (DatosPaciente datos : listaDatos) {
                        System.out.println("Procesando datos de la medición numero " + cont);
                        System.out.println("Persistiendo datos...");
                        Database db = new Database();
                        db.persistir(datos);

                        System.out.println("Enviando datos al servidor FHIR...");
                        Fhir fhirHelper = new Fhir();
                        fhirHelper.sendData(datos);

                        System.out.println("");
                        System.out.println("");
                        
                        cont ++;
                        try {
                        	System.out.println("Esperando 20 segundos antes de procesar el siguiente paciente...");
							Thread.sleep(20000);
						} catch (InterruptedException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
                    }
                    
                    System.out.println("");
                    System.out.println("Proceso completado correctamente.");
                    System.out.println("Volviendo al menú principal...");
                    System.out.println("");
                    
                    break;

                case 2:
                    continuar = false;
                    break;

                default:
                    System.out.println("Opción no válida. Por favor, intente de nuevo.");
            }

            if (continuar) {
                System.out.println("");
                System.out.println("======================================");
                System.out.print("Presione Enter para continuar...");
                scan.nextLine();  // Wait for user to press Enter
            }
        }

        scan.close();
        System.out.println("¡Hasta luego!");
    }
}