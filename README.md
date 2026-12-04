# VIS – Informační systém pro správu kuchyně

Semestrální projekt z předmětu Vývoj informačních systémů. Aplikace slouží ke správě surovin a skladových zásob, evidenci receptů a plánování jídel v gastronomickém provozu.

## Obsah projektu

| Část | Popis | Složka |
| --- | --- | --- |
| **Backend** | REST API v Javě se Spring Boot, aplikační logika a ukládání dat do PostgreSQL nebo CSV | [REST](./REST) |
| **Frontend** | Webové rozhraní v Reactu a TypeScriptu pro práci se skladem, surovinami, recepty a plány | [UI](./UI) |
| **Dokumentace** | Vize projektu, UML diagramy, návrhy obrazovek a popis použitých návrhových vzorů | [Documentation](./Documentation) |

## Hlavní funkce

- Správa surovin, kategorií a minimálních zásob.
- Evidence dodávek, expirací a odpisů ze skladu.
- Tvorba receptů se surovinami, postupem a počtem porcí.
- Plánování jídel a výpočet dostupných porcí i chybějících surovin.
- Potvrzení přípravy jídla s odečtením zásob podle expirace.
- Přihlášení uživatelů s rolí administrátora nebo běžného uživatele.

## Použité technologie

- **Backend:** Java 21, Spring Boot, JDBC, Maven.
- **Ukládání dat:** PostgreSQL nebo CSV, Docker Compose pro databázi.
- **Frontend:** React, TypeScript, Vite.
- **Dokumentace:** LaTeX, UML.
