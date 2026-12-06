# Evolio frontend

Plain HTML, CSS and JavaScript. No installation needed: open `homepage/index.html` in a browser.

| Folder | Content |
| --- | --- |
| `homepage/` | Home page |
| `course-service/` | Course page (starter) |
| `navbar/` | Reusable navigation bar |
| `footer/` | Reusable footer |
| `shared/` | Common colors, buttons, logo |

## Use the navbar and footer in a new page

Create a folder next to the others, then add to its HTML page:

```html
<head>
  <link rel="stylesheet" href="../shared/base.css">
  <link rel="stylesheet" href="../navbar/navbar.css">
  <link rel="stylesheet" href="../footer/footer.css">
  <script src="../navbar/navbar.js"></script>
  <script src="../footer/footer.js"></script>
</head>
<body>
  <div class="container">
    <evolio-navbar></evolio-navbar>
    <main><!-- your content --></main>
    <evolio-footer></evolio-footer>
  </div>
</body>
```

Copy the font and icon links from `homepage/index.html` too.
To change the navbar or footer on every page, edit only its `.js` or `.css` file.
