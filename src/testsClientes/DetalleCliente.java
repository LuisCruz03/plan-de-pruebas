package testsClientes;

import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

public class DetalleCliente {

    WebDriver driver;
    WebDriverWait wait;
    final String BASE = "https://belleza-femenina-system-admin-production.up.railway.app";

    @BeforeClass
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterClass
    public void tearDown() {
        // driver.quit(); // 🔸 Descomenta si querés cerrar el navegador automáticamente
       
    }

    @Test(priority = 1)
    public void verDetalleCliente() {
        // 1️⃣ Iniciar sesión
        driver.get(BASE);

        WebElement usuario = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("usuario")));
        usuario.clear();
        usuario.sendKeys("luis");

        WebElement contrasenia = driver.findElement(By.name("contrasenia"));
        contrasenia.clear();
        contrasenia.sendKeys("#Prueba123");

        WebElement btnLogin = driver.findElement(By.cssSelector("button.btnFeminine, button[class*='btnFeminine']"));
        btnLogin.click();

        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlContains("/inicio"),
            ExpectedConditions.urlContains("/panel"),
            ExpectedConditions.urlContains("/dashboard")
        ));
        System.out.println("✅ Sesión iniciada correctamente");

        // 2️⃣ Ir al módulo de clientes
        driver.get(BASE + "/clientes");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("table")));
        System.out.println("✅ Vista de Clientes cargada correctamente");

        // 3️⃣ Capturar datos del primer cliente
        WebElement fila = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//table/tbody/tr[1]")
        ));
        String nombreCliente = fila.findElement(By.xpath("./td[2]")).getText();
        String apellidoCliente = fila.findElement(By.xpath("./td[3]")).getText();
        String emailCliente = fila.findElement(By.xpath("./td[4]")).getText();
        String telefonoCliente = fila.findElement(By.xpath("./td[5]")).getText();

        System.out.println("🧾 Verificando detalle del cliente: " + nombreCliente + " " + apellidoCliente);

        // 4️⃣ Click en botón "Show"
        WebElement botonShow = fila.findElement(By.xpath(".//a[contains(., 'Show')]"));
        botonShow.click();
        System.out.println("🖱️ Click en 'Show' ejecutado");

        // 5️⃣ Esperar redirección a la vista de detalle
        wait.until(ExpectedConditions.urlMatches(".*/clientes/\\d+$"));
        String currentUrl = driver.getCurrentUrl();
        System.out.println("🌐 Redirigido a: " + currentUrl);

        // 6️⃣ Validar encabezado “Show Cliente”
        WebElement tituloDetalle = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//span[contains(.,'Show Cliente')]")
        ));
        Assert.assertTrue(tituloDetalle.isDisplayed(), "❌ No se encontró el título 'Show Cliente'.");
        System.out.println("✅ Título 'Show Cliente' visible correctamente.");

        // 7️⃣ Validar que los campos Nombre, Apellido, Email y Teléfono estén presentes
        WebElement body = driver.findElement(By.tagName("body"));
        String contenido = body.getText();

        Assert.assertTrue(contenido.contains("Nombre:"), "❌ Campo 'Nombre' no encontrado.");
        Assert.assertTrue(contenido.contains("Apellido:"), "❌ Campo 'Apellido' no encontrado.");
        Assert.assertTrue(contenido.contains("Email:"), "❌ Campo 'Email' no encontrado.");
        Assert.assertTrue(contenido.contains("Telefono:"), "❌ Campo 'Telefono' no encontrado.");

        // 8️⃣ Verificar coincidencia de datos
        Assert.assertTrue(contenido.contains(nombreCliente), "❌ El nombre no coincide.");
        Assert.assertTrue(contenido.contains(apellidoCliente), "❌ El apellido no coincide.");
        Assert.assertTrue(contenido.contains(emailCliente), "❌ El correo no coincide.");
        Assert.assertTrue(contenido.contains(telefonoCliente), "❌ El teléfono no coincide.");

        System.out.println("✅ Datos del cliente mostrados correctamente:");
        System.out.println("   Nombre: " + nombreCliente);
        System.out.println("   Apellido: " + apellidoCliente);
        System.out.println("   Email: " + emailCliente);
        System.out.println("   Teléfono: " + telefonoCliente);

        // 9️⃣ Clic en botón “Back” para regresar al listado
        WebElement btnBack = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//a[contains(., 'Back')]")
        ));
        btnBack.click();

        wait.until(ExpectedConditions.urlContains("/clientes"));
        System.out.println("🔙 Click en 'Back' ejecutado correctamente. Redirigido al listado de clientes.");

        System.out.println("🎉 Prueba de visualización de detalle de cliente completada con éxito.");
    }
}
