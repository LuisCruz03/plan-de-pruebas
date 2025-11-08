package testsVentas;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class RegistrarVenta {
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
       // driver.quit(); // 🔸 Comentar si querés mantener el navegador abierto
      
   }
	
	@Test(priority = 0)
   public void validar() {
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

       driver.get(BASE + "/ventas");

       System.out.println("Página de Ventas cargada correctamente");
       
       WebElement btnNuevaVenta = wait.until(ExpectedConditions.elementToBeClickable(
               By.cssSelector("a.btn.btn-primary.btn-sm.float-right")
       ));
       
       btnNuevaVenta.click();
       System.out.println("Vista en 'Nueva Venta' ejecutado");
       
       wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("formVenta")));

     
       WebElement clienteInput = driver.findElement(By.id("clienteInput"));
       clienteInput.sendKeys("Luis"); // Puedes cambiar el nombre
       pause(1000);
       WebElement clienteSeleccion = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("#clientesList a")));
       clienteSeleccion.click();

       
       Select productoSelect = new Select(driver.findElement(By.id("producto")));
       productoSelect.selectByIndex(1); // Selecciona el primer producto de la lista

      
       pause(1000);
       Select varianteSelect = new Select(driver.findElement(By.id("variante")));
       varianteSelect.selectByIndex(1); // Selecciona la primera variante disponible

     
       WebElement cantidadInput = driver.findElement(By.id("cantidad"));
       cantidadInput.sendKeys("2");

      
       driver.findElement(By.id("agregar")).click();

       
       WebElement tabla = driver.findElement(By.id("tablaDetalles"));
       Assert.assertTrue(tabla.getText().contains("Color") || tabla.getText().contains("Variante"),
               "No se agregó correctamente el producto a la tabla.");

      
       driver.findElement(By.cssSelector("button.btn-success")).click();

       
       pause(2000);
       boolean exito = driver.getPageSource().contains("Venta registrada exitosamente.");
       Assert.assertTrue(exito, "No se confirmó el registro de la venta.");
       System.out.println("Venta registrada correctamente");
   }
	private void pause(int ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { e.printStackTrace(); }
    }
}
