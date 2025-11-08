package testsClientes;

import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

public class RegistrarCliente {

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
        // driver.quit(); // 🔸 Descomentar si querés cerrar el navegador automáticamente
        
    }

    @Test(priority = 0)
    public void registrar() {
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
        System.out.println("Sesión iniciada correctamente");

        // 2️⃣ Ir al módulo de clientes
        driver.get(BASE + "/clientes");
        System.out.println("Vista de Clientes cargada correctamente");

        // 3️⃣ Clic en botón "Create New"
        WebElement btnNuevo = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//a[contains(., 'Create New')]")
        ));
        btnNuevo.click();
        System.out.println("Click en 'Create New' ejecutado");

        // 4️⃣ Esperar el formulario
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("nombre")));

        // 5️⃣ Llenar el formulario con datos de prueba
        WebElement nombre = driver.findElement(By.id("nombre"));
        WebElement apellido = driver.findElement(By.id("apellido"));
        WebElement email = driver.findElement(By.id("email"));
        WebElement telefono = driver.findElement(By.id("telefono"));
        WebElement password = driver.findElement(By.id("password"));

        nombre.sendKeys("Alan");
        apellido.sendKeys("Lopez");
        email.sendKeys("alan.lopez"+ "@gmail.com"); 
        telefono.sendKeys("7012-3456");
        password.sendKeys("#cliente123");

        System.out.println("Datos del cliente completados correctamente");

        // 6️⃣ Click en “Submit”
        WebElement btnSubmit = driver.findElement(By.xpath("//button[contains(., 'Submit')]"));
        btnSubmit.click();
        System.out.println("Click en 'Submit' ejecutado");

        // 7️⃣ Validar redirección y mensaje de éxito
        wait.until(ExpectedConditions.urlContains("/clientes"));

        WebElement mensajeExito = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//div[contains(@class,'alert-success')]")
        ));

        String textoMensaje = mensajeExito.getText().trim();
        Assert.assertTrue(textoMensaje.toLowerCase().contains("creado") || textoMensaje.toLowerCase().contains("correctamente"),
            "No se detectó mensaje de éxito tras registrar cliente.");

        System.out.println("Mensaje de éxito detectado: " + textoMensaje);
        System.out.println("Redirección a lista de clientes confirmada.");
        System.out.println("Cliente registrado correctamente en el sistema.");
    }
}
