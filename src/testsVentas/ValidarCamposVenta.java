package testsVentas;

import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

public class ValidarCamposVenta {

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
        // driver.quit();
    }

    @Test(priority = 0)
    public void validarCamposObligatorios() {
        driver.get(BASE);

        // Iniciar sesión
        WebElement usuario = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("usuario")));
        usuario.clear();
        usuario.sendKeys("luis");

        WebElement contrasenia = driver.findElement(By.name("contrasenia"));
        contrasenia.clear();
        contrasenia.sendKeys("#Prueba123");

        driver.findElement(By.cssSelector("button.btnFeminine")).click();
        wait.until(ExpectedConditions.urlContains("/inicio"));
        System.out.println(""
        		+ "Sesión iniciada correctamente");

        // Ir al formulario de ventas
        driver.get(BASE + "/ventas");
        WebElement btnNuevaVenta = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("a.btn.btn-primary.btn-sm.float-right")));
        btnNuevaVenta.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("formVenta")));
        System.out.println("Formulario de venta cargado.");

        // 1️⃣ Intentar guardar sin rellenar nada
        WebElement btnGuardar = driver.findElement(By.cssSelector("button.btn.btn-success"));
        btnGuardar.click();
        pause(1000);

        // 2️⃣ Verificar que el campo cliente sigue siendo el foco (validación nativa)
        WebElement clienteInput = driver.findElement(By.id("clienteInput"));
        WebElement elementoActivo = driver.switchTo().activeElement();
        if (elementoActivo.equals(clienteInput)) {
            System.out.println("El navegador bloqueó el envío y mantiene el foco en el campo cliente");
        } else {
            Assert.fail("El sistema no bloqueó el envío del formulario aunque el cliente estaba vacío.");
        }

        // 3️⃣ Ingresar cliente (Luis)
        clienteInput.sendKeys("Luis");
        pause(1000);
        WebElement clienteSeleccion = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("#clientesList a")));
        clienteSeleccion.click();
        System.out.println("Cliente seleccionado correctamente.");

        // 4️⃣ Verificar si hay productos en la tabla
        WebElement tabla = driver.findElement(By.id("tablaDetalles"));
        boolean hayProductos = tabla.findElements(By.tagName("tr")).size() > 1;

        // Intentar guardar y verificar resultado
        btnGuardar.click();
        pause(2000);

        boolean ventaRegistrada = driver.getPageSource().contains("Venta registrada exitosamente");
        if (!hayProductos && ventaRegistrada) {
            System.out.println("ERROR: El sistema permitió guardar una venta sin productos.");
            Assert.fail("El sistema permitió registrar una venta sin productos, lo cual es incorrecto.");
        } else {
            System.out.println("El sistema bloqueó el registro sin productos como se esperaba.");
        }

        System.out.println("Prueba finalizada.");
    }

    private void pause(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { e.printStackTrace(); }
    }
}
