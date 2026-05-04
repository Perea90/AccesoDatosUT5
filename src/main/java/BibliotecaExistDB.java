import org.xmldb.api.DatabaseManager;
import org.xmldb.api.base.Collection;
import org.xmldb.api.base.Database;
import org.xmldb.api.base.Resource;
import org.xmldb.api.base.ResourceIterator;
import org.xmldb.api.base.ResourceSet;
import org.xmldb.api.modules.CollectionManagementService;
import org.xmldb.api.modules.XMLResource;
import org.xmldb.api.modules.XPathQueryService;

public class BibliotecaExistDB {

    private static final String URI = "xmldb:exist://localhost:8080/exist/xmlrpc";
    private static final String USUARIO = "admin";
    private static final String PASSWORD = "";

    public static void main(String[] args) {

        Collection root = null;
        Collection biblioteca = null;

        try {
            // 1. Registrar el driver de eXist-db
            Class<?> cl = Class.forName("org.exist.xmldb.DatabaseImpl");
            Database database = (Database) cl.getDeclaredConstructor().newInstance();
            database.setProperty("create-database", "true");
            DatabaseManager.registerDatabase(database);

            System.out.println("Conexión con eXist-db preparada correctamente.");

            // 2. Acceder a /db
            root = DatabaseManager.getCollection(URI + "/db", USUARIO, PASSWORD);

            if (root == null) {
                System.out.println("No se pudo acceder a la colección raíz /db.");
                return;
            }

            // 3. Crear /db/Biblioteca si no existe
            biblioteca = DatabaseManager.getCollection(URI + "/db/Biblioteca", USUARIO, PASSWORD);

            if (biblioteca == null) {
                CollectionManagementService service =
                        (CollectionManagementService) root.getService(
                                "CollectionManagementService", "1.0"
                        );

                biblioteca = service.createCollection("Biblioteca");
                System.out.println("Colección /db/Biblioteca creada correctamente.");
            } else {
                System.out.println("La colección /db/Biblioteca ya existe.");
            }

            // 4. Crear documento libros.xml
            String contenidoXml = """
                    <biblioteca>
                        <libro>
                            <titulo>Acceso a Datos</titulo>
                            <autor>María López</autor>
                            <precio>29.95</precio>
                        </libro>
                    </biblioteca>
                    """;

            XMLResource recurso = (XMLResource) biblioteca.createResource(
                    "libros.xml",
                    "XMLResource"
            );

            recurso.setContent(contenidoXml);
            biblioteca.storeResource(recurso);

            System.out.println("Documento libros.xml añadido correctamente.");

            // 5. Añadir nodo <editorial> mediante XQuery Update
            XPathQueryService queryService =
                    (XPathQueryService) biblioteca.getService("XPathQueryService", "1.0");

            String update = """
                    update insert <editorial>Ediciones DAM</editorial>
                    into doc('/db/Biblioteca/libros.xml')/biblioteca/libro
                    """;

            queryService.query(update);

            System.out.println("Nodo <editorial> añadido correctamente.");

            // 6. Consultar títulos mediante XQuery
            String consultaTitulos = """
                    for $titulo in doc('/db/Biblioteca/libros.xml')/biblioteca/libro/titulo
                    return $titulo
                    """;

            ResourceSet resultado = queryService.query(consultaTitulos);
            ResourceIterator iterator = resultado.getIterator();

            System.out.println("Títulos encontrados:");

            while (iterator.hasMoreResources()) {
                Resource res = iterator.nextResource();
                System.out.println(res.getContent());
            }

            // 7. Eliminar documento libros.xml
            Resource documento = biblioteca.getResource("libros.xml");

            if (documento != null) {
                biblioteca.removeResource(documento);
                System.out.println("Documento libros.xml eliminado correctamente.");
            } else {
                System.out.println("No se encontró el documento libros.xml para eliminar.");
            }

        } catch (Exception e) {
            System.out.println("Error durante la ejecución:");
            e.printStackTrace();

        } finally {
            try {
                if (biblioteca != null) {
                    biblioteca.close();
                }
                if (root != null) {
                    root.close();
                }
                System.out.println("Conexiones cerradas correctamente.");
            } catch (Exception e) {
                System.out.println("Error al cerrar las conexiones.");
                e.printStackTrace();
            }
        }
    }
}