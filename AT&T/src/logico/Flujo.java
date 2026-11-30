package logico;

import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Flujo implements Runnable
{
  private Socket socket;

  public Flujo(Socket socket)
  {
    this.socket = socket;
  }

  @Override
  public void run()
  {
    try (DataInputStream entrada = new DataInputStream(socket.getInputStream()))
    {
      String nombreArchivo = entrada.readUTF();
      long tamano = entrada.readLong();

      File carpeta = new File("respaldos");
      if (!carpeta.exists())
      {
        carpeta.mkdir();
      }

      String fechaHora = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
      File destino = new File(carpeta, fechaHora + "_" + nombreArchivo);

      try (FileOutputStream salidaArchivo = new FileOutputStream(destino))
      {
        byte[] buffer = new byte[4096];
        long restantes = tamano;
        int leidos;

        while (restantes > 0 && (leidos = entrada.read(buffer, 0, (int) Math.min(buffer.length, restantes))) != -1)
        {
          salidaArchivo.write(buffer, 0, leidos);
          restantes -= leidos;
        }
        salidaArchivo.flush();
      }

      System.out.println("Respaldo de " + nombreArchivo + " guardado en: " + destino.getPath());
    }
    catch (IOException ioe)
    {
      System.out.println("Error en el flujo del cliente: " + ioe);
    }
    finally
    {
      try
      {
        if (socket != null && !socket.isClosed())
        {
          socket.close();
        }
      }
      catch (IOException ioe)
      {
        System.out.println("Error al cerrar socket: " + ioe);
      }
    }
  }
}