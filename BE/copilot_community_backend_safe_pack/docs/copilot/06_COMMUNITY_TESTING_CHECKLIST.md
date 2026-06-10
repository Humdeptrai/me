# 06 — Community Testing Checklist

## Compile safety

Run:

```bash
cd BE
./mvnw test
```

If test suite is not stable, run:

```bash
cd BE
./mvnw -DskipTests package
```

## Auth regression smoke checklist

Do not skip this.

Existing flows that must still compile and behave the same:

- `POST /auth/register/request`
- `GET /auth/register/confirm`
- `POST /auth/login`
- `POST /auth/google`
- `POST /auth/refresh`
- `POST /auth/forgot-password`
- `POST /auth/reset-password`

## Unit tests

### PostService

Happy cases:

- Create post.
- Get published post.
- Search by keyword.
- Filter by category.
- Get user posts.
- Update own post.
- Delete own post.

Bad cases:

- Post not found.
- Update another user's post.
- Delete another user's post.
- Create post with blank content.
- Comment on hidden/deleted post.

### CommentService

Happy cases:

- Create root comment.
- Create reply comment.
- Get nested comments.
- Update own comment.
- Delete own comment.

Bad cases:

- Parent comment not found.
- Parent comment belongs to another post.
- Comment depth exceeded.
- Update another user's comment.

### PostEmoteService

Happy cases:

- Add emote.
- Update existing emote type.
- Remove emote.
- Get emote summary.

Bad cases:

- Invalid emote type.
- Emote on deleted/hidden post.

### SavedPostService

Happy cases:

- Save post.
- Unsave post.
- Get saved posts by folder.
- Get saved posts without folder.

Bad cases:

- Save duplicate post.
- Folder not found.
- Folder belongs to another user.
- Unsave missing saved post.

### CategoryService

Happy cases:

- Create category.
- Update category.
- Get categories.
- Delete category.

Bad cases:

- Duplicate category name.
- Category not found.
- Non-admin creates category.

## Integration tests

Minimum controller tests:

```text
PostController
CommentController
PostInteractionController
SavedPostFolderController
CategoryController
```

Test:

- response wrapper shape
- pagination
- validation error
- unauthorized access
- forbidden owner action
