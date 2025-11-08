package testsVentas;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class DetalleVenta {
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
       // driver.quit(); // 
      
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
       

       
       
       wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("table")));
       
       System.out.println("Vista de Ventas cargada correctamente");

      
       WebElement botonDetalle = wait.until(ExpectedConditions.elementToBeClickable(
           By.xpath("//a[contains(@class, 'btn-success') and contains(., 'Detalle')]")
       ));

      
       WebElement fila = botonDetalle.findElement(By.xpath("./ancestor::tr"));
       String idVenta = fila.findElement(By.xpath("./td[1]")).getText();
       String cliente = fila.findElement(By.xpath("./td[2]")).getText();

       System.out.println("Probando el botón Detalle para ID Venta: " + idVenta + " | Cliente: " + cliente);

     
       botonDetalle.click();

      
       wait.until(ExpectedConditions.urlContains("/detalleVenta"));
       String currentUrl = driver.getCurrentUrl();
       System.out.println("Redirigido a: " + currentUrl);

       
       WebElement tituloDetalle = wait.until(ExpectedConditions.visibilityOfElementLocated(
           By.xpath("//h6[contains(., 'Detalle Venta')]")
       ));
       Assert.assertTrue(tituloDetalle.isDisplayed(), "El título 'Detalle Venta' no está visible.");
       System.out.println("Vista 'Detalle Venta' cargada correctamente.");

      
       WebElement tabla = wait.until(ExpectedConditions.visibilityOfElementLocated(
           By.xpath("//table[contains(@class, 'tablaCompraCompleta')]")
       ));

       List<WebElement> encabezados = tabla.findElements(By.xpath(".//thead/tr/th"));
       Assert.assertTrue(encabezados.size() >= 5, "No se encontraron los encabezados esperados en la tabla.");

       System.out.println("Encabezados de tabla detectados correctamente:");
       for (WebElement th : encabezados) {
           System.out.println("   - " + th.getText());
       }

       
       List<WebElement> filas = tabla.findElements(By.xpath(".//tbody/tr"));
       Assert.assertTrue(filas.size() > 0, "No se encontraron productos en el detalle de venta.");

       
       System.out.println("Productos en el detalle de la venta:");
       for (WebElement productoFila : filas) {
           List<WebElement> celdas = productoFila.findElements(By.tagName("td"));
           if (celdas.size() >= 5) {
               String nombre = celdas.get(0).getText();
               String estilo = celdas.get(1).getText();
               String precio = celdas.get(2).getText();
               String cantidad = celdas.get(3).getText();
               String subtotal = celdas.get(4).getText();
               System.out.println(nombre + " | " + estilo + " | " + precio + " | " + cantidad + " u. | Subtotal: " + subtotal);
           }
       }

       System.out.println("Validación completa del detalle de venta realizada con éxito.");
       
	}
}
