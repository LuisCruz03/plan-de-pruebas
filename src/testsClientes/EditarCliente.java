package testsClientes;

import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

public class EditarCliente {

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
    public void editarClienteExistente() {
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

        // 3️⃣ Seleccionar el primer botón "Edit"
        WebElement botonEditar = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//a[contains(@class,'btn') and contains(.,'Edit')]")
        ));
        botonEditar.click();
        System.out.println("🖱️ Click en 'Edit' ejecutado");

        // 4️⃣ Esperar que cargue el formulario de edición
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("nombre")));

        // 5️⃣ Capturar valores actuales para referencia
        WebElement nombre = driver.findElement(By.id("nombre"));
        WebElement apellido = driver.findElement(By.id("apellido"));
        WebElement telefono = driver.findElement(By.id("telefono"));

        String nombreAnterior = nombre.getAttribute("value");
        String apellidoAnterior = apellido.getAttribute("value");
        String telefonoAnterior = telefono.getAttribute("value");

        // 6️⃣ Editar campos
        nombre.clear();
        nombre.sendKeys(nombreAnterior + " Editado");

        apellido.clear();
        apellido.sendKeys(apellidoAnterior + " Actualizado");

        telefono.clear();
        telefono.sendKeys("1111-2222"); // pequeño cambio en número

        System.out.println("✏️ Campos modificados:");
        System.out.println("   Nombre: " + nombreAnterior + " → " + nombre.getAttribute("value"));
        System.out.println("   Apellido: " + apellidoAnterior + " → " + apellido.getAttribute("value"));
        System.out.println("   Teléfono: " + telefonoAnterior + " → " + telefono.getAttribute("value"));

        // 7️⃣ Click en botón "Submit"
        WebElement btnSubmit = driver.findElement(By.xpath("//button[contains(., 'Submit')]"));
        btnSubmit.click();
        System.out.println("🖱️ Click en 'Submit' ejecutado");

        // 8️⃣ Esperar redirección a la lista de clientes
        wait.until(ExpectedConditions.urlContains("/clientes"));

        // 9️⃣ Validar mensaje de éxito
        WebElement mensajeExito = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//div[contains(@class,'alert-success')]")
        ));
        String textoMensaje = mensajeExito.getText().trim();
        Assert.assertTrue(
            textoMensaje.toLowerCase().contains("actualizado") || textoMensaje.toLowerCase().contains("editado"),
            "❌ No se detectó mensaje de éxito tras editar cliente."
        );

        System.out.println("✅ Mensaje de éxito detectado: " + textoMensaje);
        System.out.println("✅ Redirección a lista de clientes confirmada.");
        System.out.println("🎉 Cliente editado correctamente en el sistema.");
    }
}
