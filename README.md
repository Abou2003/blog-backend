# blog-backend

API REST du **Blog Personnel** : Spring Boot 4, Spring Security (JWT), Spring Data JPA, MySQL, Swagger (springdoc).

## Lancer le projet

1. Démarrer MySQL (la base `blog_db` est créée automatiquement).
2. Adapter si besoin `src/main/resources/application.properties` ou définir les variables d'environnement `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`.
3. Lancer `DemoApplication` depuis l'IDE, ou `mvn spring-boot:run`.
4. Ouvrir Swagger : <http://localhost:8080/swagger-ui.html>

## Tester avec Swagger

1. `POST /api/auth/register` : créer un compte et copier le `token` de la réponse.
2. Cliquer sur **Authorize** (en haut à droite) et coller le token.
3. Les routes protégées sont maintenant utilisables.

## Organisation du code (`com.example.demo`)

| Package | Rôle |
|---|---|
| `config` | Configuration Spring Security (CORS, JWT) et Swagger |
| `security` | `JwtUtil` (création/lecture du token) et `JwtFilter` |
| `entity` | Entités JPA : `User`, `Article`, `Friendship`, `Comment` |
| `repository` | Accès aux données (Spring Data JPA) |
| `dto` | Objets d'entrée/sortie de l'API |
| `service` | Logique métier |
| `controller` | Routes REST |

## Routes prévues

| Contrôleur | Routes |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login` |
| Articles | `POST /api/articles`, `GET /api/articles/mine`, `GET /api/articles/feed`, `GET /api/articles/{id}`, `PUT /api/articles/{id}`, `DELETE /api/articles/{id}` |
| Utilisateurs | `GET /api/users/search?username=` |
| Amis | `POST /api/friends/{userId}`, `GET /api/friends`, `DELETE /api/friends/{userId}` |
| Commentaires (bonus) | `POST` / `GET /api/articles/{id}/comments`, `DELETE /api/comments/{id}` |

## Workflow Git

- `main` : version stable
- `dev` : intégration
- `feature/xxx` : une branche par fonctionnalité, fusionnée dans `dev` (`git merge --no-ff`)
- Messages de commit : `feat:`, `fix:`, `docs:`, `refactor:`, `chore:`

Ordre de développement : `feature/auth` → `feature/articles` → `feature/friends` → `feature/feed` → `feature/comments` (bonus) → `chore/deploy`.
