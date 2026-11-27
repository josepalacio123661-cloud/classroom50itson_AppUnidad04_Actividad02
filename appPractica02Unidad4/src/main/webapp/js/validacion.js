document.addEventListener("DOMContentLoaded", function() {
    const form = document.getElementById("loginForm");

    form.addEventListener("submit", function(event) {
        const usuario = document.getElementById("usuario").value.trim();
        const contrasena = document.getElementById("password").value.trim();

        // Validación de campos vacíos
        if (usuario === "" || contrasena === "") {
            // Detiene el envío del formulario al servidor
            event.preventDefault(); 
            alert("Error: Todos los campos son obligatorios.");
        }
    });
});