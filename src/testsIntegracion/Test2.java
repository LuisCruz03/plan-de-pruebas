package testsIntegracion;

import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

public class Test2 {

    WebDriver driver;
    WebDriverWait wait;
    final String ADMIN = "https://belleza-femenina-system-admin-production.up.railway.app";
    final String WEB = "https://belleza-femenina-system-production-f457.up.railway.app";

    String emailGenerado;
    String passwordCliente = "Test@12345"; // Contraseña válida según patrón

    @BeforeClass
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @AfterClass
    public void tearDown() {
        // driver.quit();
    }

    @Test(priority = 1)
    public void registrarClienteDesdeAdmin() {
       
    	driver.get(ADMIN);
    	
    	emailGenerado = "clienteIntegracion"  + "@gmail.com";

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
        driver.get(ADMIN + "/clientes");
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
        driver.findElement(By.id("nombre")).sendKeys("Prueba");
	    driver.findElement(By.id("apellido")).sendKeys("Integracion");
	    driver.findElement(By.id("email")).sendKeys(emailGenerado);
	    driver.findElement(By.id("telefono")).sendKeys("7012-3456");
	    driver.findElement(By.id("password")).sendKeys(passwordCliente);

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
    	

        System.out.println("Cliente registrado correctamente en el sistema administrativo");
        System.out.println("Email registrado: " + emailGenerado);
        
    }

    @Test(priority = 2, dependsOnMethods = "registrarClienteDesdeAdmin")
    public void validarInicioSesionEnWeb() {
        // 1️⃣ Ir a la página web pública
        driver.get(WEB);

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("nav.navbar")));
        System.out.println("Página web principal cargada correctamente");

        // 2️⃣ Abrir el dropdown “Mi Cuenta”
        WebElement dropdownCuenta = wait.until(ExpectedConditions.elementToBeClickable(
            By.cssSelector("a.nav-link.navLink.dropdown-toggle.userDropdown")
        ));
        dropdownCuenta.click();
        System.out.println("Menú 'Mi Cuenta' desplegado");

        // 3️⃣ Hacer clic en “Iniciar Sesión”
        WebElement opcionLogin = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//a[contains(.,'Iniciar Sesión')]")
        ));
        opcionLogin.click();
        System.out.println("Clic en 'Iniciar Sesión' dentro del menú desplegable");

        // 4️⃣ Esperar a que cargue el formulario de login
        wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//h1[contains(.,'Iniciar Sesión')]")
        ));
        System.out.println("Formulario de inicio de sesión visible");

        // 5️⃣ Ingresar las credenciales del nuevo cliente
        WebElement emailInput = driver.findElement(By.name("email"));
        WebElement passwordInput = driver.findElement(By.name("password"));
        emailInput.clear();
        emailInput.sendKeys(emailGenerado);
        passwordInput.clear();
        passwordInput.sendKeys(passwordCliente);

        WebElement btnLogin = driver.findElement(By.xpath("//button[contains(.,'Iniciar sesión')]"));
        btnLogin.click();
        System.out.println("Intentando iniciar sesión con el nuevo cliente");

        // 6️⃣ Esperar que se cargue la página principal ya logueado
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlToBe(WEB + "/"),
            ExpectedConditions.urlContains("/home"),
            ExpectedConditions.presenceOfElementLocated(By.cssSelector("nav.navbar"))
        ));
        System.out.println("Sesión del cliente iniciada correctamente.");

        // 7️⃣ Abrir de nuevo el dropdown “Mi Cuenta” y hacer clic en “Perfil”
        WebElement dropdownCuenta2 = wait.until(ExpectedConditions.elementToBeClickable(
            By.cssSelector("a.nav-link.navLink.dropdown-toggle.userDropdown")
        ));
        dropdownCuenta2.click();
        System.out.println("Menú 'Mi Cuenta' desplegado nuevamente");

        WebElement opcionPerfil = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//a[contains(.,'Perfil')]")
        ));
        opcionPerfil.click();
        System.out.println("Clic en 'Perfil' ejecutado");

        // 8️⃣ Esperar la vista /perfil
        wait.until(ExpectedConditions.urlContains("/perfil"));
        String urlActual = driver.getCurrentUrl();
        Assert.assertTrue(urlActual.contains("perfil"), "No se redirigió a la vista de perfil.");
        System.out.println("Redirigido correctamente a: " + urlActual);

        // 9️⃣ Validar encabezado y datos del perfil
        WebElement encabezado = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//h2[contains(.,'Bienvenido')]")
        ));
        Assert.assertTrue(encabezado.getText().contains("Prueba"), "El nombre del cliente no se muestra correctamente.");
        System.out.println("Encabezado 'Bienvenido' visible con el nombre del cliente.");

        WebElement body = driver.findElement(By.tagName("body"));
        String contenido = body.getText();

        Assert.assertTrue(contenido.contains("Prueba"), "Nombre no encontrado en el perfil.");
        Assert.assertTrue(contenido.contains("Integracion"), "Apellido no encontrado en el perfil.");
        Assert.assertTrue(contenido.contains(emailGenerado), "Email no encontrado en el perfil.");

        System.out.println("Datos del cliente verificados en la vista de perfil:");
        System.out.println("Nombre: Prueba");
        System.out.println("Apellido: Integracion");
        System.out.println("Email: " + emailGenerado);

        System.out.println("Integración entre Clientes (Admin) y Autenticación (Web) validada correctamente.");
    }

}
