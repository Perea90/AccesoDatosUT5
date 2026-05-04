import org.basex.api.client.ClientSession;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public class AutoresBaseX {

    private static final String HOST = "localhost";
    private static final int PUERTO = 1984;
    private static final String USUARIO = "admin";
    private static final String PASSWORD = "admin";

    public static void main(String[] args) {

        ClientSession session = null;

        try {
            // 1. Conexión con el servidor BaseX
            session = new ClientSession(HOST, PUERTO, USUARIO, PASSWORD);
            System.out.println("Conexión con BaseX realizada correctamente.");

            // 2. Documento XML inicial
            String xmlAutores = """
                    <autores>
                        <autor id="1">
                            <nombre>Ana Pérez</nombre>
                            <nacionalidad>España</nacionalidad>
                        </autor>
                        <autor id="2">
                            <nombre>John Smith</nombre>
                            <nacionalidad>Reino Unido</nacionalidad>
                        </autor>
                    </autores>
                    """;

            // 3. Eliminar la base de datos si ya existía
            try {
                session.execute("DROP DB AutoresDB");
                System.out.println("Base de datos AutoresDB anterior eliminada.");
            } catch (Exception e) {
                System.out.println("No existía una base de datos AutoresDB previa.");
            }

            // 4. Crear la base de datos AutoresDB
            session.create(
        "AutoresDB",
        new ByteArrayInputStream(xmlAutores.getBytes(StandardCharsets.UTF_8))
);
            System.out.println("Base de datos AutoresDB creada correctamente.");

            // 5. Consulta XQuery: autores españoles antes de la actualización
            String consultaAutoresEspanoles = """
                    for $autor in db:get('AutoresDB')/autores/autor
                    where $autor/nacionalidad = 'España'
                    return $autor/nombre
                    """;

            String resultadoAntes = session.query(consultaAutoresEspanoles).execute();

            System.out.println("Autores españoles antes de la actualización:");
            System.out.println(resultadoAntes);

            // 6. XQuery Update: añadir <premios>2</premios> al autor con id="1"
            String updatePremios = """
                    insert node <premios>2</premios>
                    into db:get('AutoresDB')/autores/autor[@id='1']
                    """;

            session.query(updatePremios).execute();

            System.out.println("Nodo <premios> añadido correctamente al autor con id='1'.");

            // 7. Mostrar resultado después de la actualización
            String consultaAutorActualizado = """
                    for $autor in db:get('AutoresDB')/autores/autor[@id='1']
                    return $autor
                    """;

            String resultadoDespues = session.query(consultaAutorActualizado).execute();

            System.out.println("Autor con id='1' después de la actualización:");
            System.out.println(resultadoDespues);

        } catch (Exception e) {
            System.out.println("Error durante la ejecución:");
            e.printStackTrace();

        } finally {
            try {
                if (session != null) {
                    session.close();
                    System.out.println("Sesión con BaseX cerrada correctamente.");
                }
            } catch (Exception e) {
                System.out.println("Error al cerrar la sesión con BaseX.");
                e.printStackTrace();
            }
        }
    }
}