// Pide confirmacion antes de enviar los formularios marcados con data-confirmar
document.addEventListener('submit', function (evento) {
    var mensaje = evento.target.getAttribute('data-confirmar');
    if (mensaje && !window.confirm(mensaje)) {
        evento.preventDefault();
    }
});

// Filtros que se aplican al cambiar el select
document.addEventListener('change', function (evento) {
    if (evento.target.matches('[data-auto-enviar]')) {
        evento.target.form.submit();
    }
});
