document.addEventListener('DOMContentLoaded', function() {

    // ---------- Get Current Page ----------

    const currentPath = window.location.pathname;


    // ---------- Set Active Navigation Link ----------

    document.querySelectorAll('.public-nav a, .toeic-nav a').forEach(link => {

        const href = link.getAttribute('href');

        if (href === '/' ? currentPath === '/' : currentPath === href || currentPath.startsWith(href + '/')) {

            link.classList.add('active');

        }

    });

});