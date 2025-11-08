package testsClientes;

import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

public class EliminarCliente {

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
    public void eliminarClienteExistente() {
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

        // 3️⃣ Capturar el nombre del primer cliente antes de eliminar
        WebElement fila = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//table/tbody/tr[1]")
        ));
        String nombreCliente = fila.findElement(By.xpath("./td[2]")).getText();
        String apellidoCliente = fila.findElement(By.xpath("./td[3]")).getText();

        System.out.println("🧾 Cliente a eliminar: " + nombreCliente + " " + apellidoCliente);

        // 4️⃣ Click en botón “Delete”
        WebElement botonEliminar = fila.findElement(By.xpath(".//button[contains(., 'Delete')]"));
        botonEliminar.click();
        System.out.println("🖱️ Click en 'Delete' ejecutado");

        // 5️⃣ Confirmar alerta del navegador
        try {
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            System.out.println("⚠️ Confirmación de eliminación detectada.");
            alert.accept();
            System.out.println("🗑️ Confirmación aceptada.");
        } catch (TimeoutException e) {
            System.out.println("⚠️ No se detectó alerta emergente, continuando...");
        }

        // 6️⃣ Validar que redirige de nuevo a /clientes
        wait.until(ExpectedConditions.urlContains("/clientes"));

        // 7️⃣ Verificar mensaje de éxito
        WebElement mensajeExito = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//div[contains(@class,'alert-success')]")
        ));
        String textoMensaje = mensajeExito.getText().trim();

        Assert.assertTrue(
            textoMensaje.toLowerCase().contains("eliminado") || textoMensaje.toLowerCase().contains("correctamente"),
            "❌ No se detectó mensaje de éxito tras eliminar cliente."
        );

        System.out.println("✅ Mensaje de éxito detectado: " + textoMensaje);
        System.out.println("🎉 Cliente eliminado correctamente del sistema.");
    }
}
