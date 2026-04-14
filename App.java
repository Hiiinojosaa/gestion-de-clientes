import java.sql.*;
import java.util.List;

public class App {
    public static void main(String[] args) {
        String url = "jdbc:sqlite:tienda.db";

        try {
            Class.forName("org.sqlite.JDBC");

            try (Connection conn = DriverManager.getConnection(url)) {

                // 1. REINICIAR BASE DE DATOS PARA RESULTADOS LIMPIOS
                Statement stmt = conn.createStatement();
                stmt.execute("DROP TABLE IF EXISTS clientes");
                stmt.execute("CREATE TABLE clientes (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT, email TEXT, " +
                        "telefono TEXT, edad INTEGER, dinero_gastado REAL, productos_comprados INTEGER)");

                ClienteDAO dao = new ClienteDAO(conn);

                // 2. INSERTAR DATOS DE PRUEBA DEL ENUNCIADO
                System.out.println("Cargando datos de prueba...");
                dao.insertar(new Cliente(0, "Ana López", "ana@example.com", "600123456", 25, 250.50, 5));
                dao.insertar(new Cliente(0, "Luis García", "luis@example.com", "600234567", 30, 1200.00, 12));
                dao.insertar(new Cliente(0, "Marta Pérez", "marta@example.com", "600345678", 22, 75.99, 1));
                dao.insertar(new Cliente(0, "Carlos Ruiz", "carlos@example.com", "600456789", 40, 560.25, 8));
                dao.insertar(new Cliente(0, "Lucía Torres", "lucia@example.com", "600567890", 28, 300.00, 4));
                dao.insertar(new Cliente(0, "Juan Sánchez", "juan@example.com", "600678901", 35, 980.10, 10));
                dao.insertar(new Cliente(0, "Elena Martín", "elena@example.com", "600789012", 27, 150.75, 2));
                dao.insertar(new Cliente(0, "Jorge Díaz", "jorge@example.com", "600890123", 45, 2000.00, 20));
                dao.insertar(new Cliente(0, "Sara Romero", "sara@example.com", "600901234", 19, 50.00, 1));
                dao.insertar(new Cliente(0, "David Navarro", "david@example.com", "600012345", 33, 425.40, 6));

                // 3. PRUEBA DE CRUD (Inserción, Actualización y Borrado de un objeto extra)
                System.out.println("\n--- EJECUTANDO OPERACIONES CRUD ---");
                Cliente temp = new Cliente(0, "Temporal", "temp@mail.com", "000", 99, 0.0, 0);
                dao.insertar(temp);

                List<Cliente> lista = dao.obtenerTodos();
                Cliente aEditar = lista.get(lista.size() - 1); // Cogemos el último (Temporal)
                aEditar.setNombre("Temporal Editado");
                dao.actualizar(aEditar);
                System.out.println("CRUD: Cliente '" + aEditar.getNombre() + "' actualizado.");

                dao.borrar(aEditar.getId());
                System.out.println("CRUD: Cliente temporal borrado con éxito.");

                // 4. RESULTADOS DE LAS CONSULTAS (Ahora con datos reales)
                System.out.println("\n" + "=".repeat(40));
                System.out.println("      RESULTADOS DE LAS CONSULTAS");
                System.out.println("=".repeat(40));

                System.out.println("1. Mayores de 30 años: " + dao.obtenerMayoresDe30().size());

                System.out.println("2. Gastado más de 500€: " + dao.obtenerGastoSuperiorA500());

                System.out.println("3. Ordenados por gasto (mayor a menor):");
                dao.obtenerOrdenadosPorGastoDesc().forEach(cli -> System.out.println("   - " + cli.getNombre() + ": " + cli.getDineroGastado() + "€"));

                System.out.println("4. Top 3 compradores (más productos):");
                dao.obtenerTop3Compradores().forEach(cli -> System.out.println("   - " + cli.getNombre() + " (" + cli.getProductosComprados() + " productos)"));

                System.out.println("5. Suma total dinero gastado: " + dao.sumaTotalGastada() + "€");

                System.out.println("6. Media de productos comprados: " + String.format("%.2f", dao.mediaProductosComprados()));

                System.out.println("7. Media gasto (Edad > 25 y Prod > 3): " + String.format("%.2f", dao.mediaGastoFiltroEspecial()) + "€");

                System.out.println("8. Clientes con gasto > 100€: " + dao.contarGastoMayor100());

                System.out.println("9. Clientes entre 30 y 50 años: " + dao.contarEdadEntre30y50());

                System.out.println("10. Gasto > 200€ (ordenado por productos ASC):");
                dao.obtenerGasto200OrdenadoProductosAsc().forEach(cli -> System.out.println("    - " + cli.getNombre() + ": " + cli.getProductosComprados() + " productos"));

                Cliente joven = dao.obtenerMasJovenGasto400();
                System.out.println("11. Cliente más joven con gasto > 400€: " + (joven != null ? joven.getNombre() + " (" + joven.getEdad() + " años)" : "Nadie"));
                System.out.println("=".repeat(40));

            }
        } catch (Exception e) {
            System.err.println("Ocurrió un error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}