# 04 — Community Implementation Plan

Implement in small safe steps. Do not do a giant refactor.

## Step 0 — Inspect first, no code

Inspect current code:

```text
BE/src/main/java/com/antidev/be/base/ApiResponse.java
BE/src/main/java/com/antidev/be/base/BaseEntity.java
BE/src/main/java/com/antidev/be/entity/User.java
BE/src/main/java/com/antidev/be/exception/ErrorCode.java
BE/src/main/java/com/antidev/be/exception/AppException.java
BE/src/main/java/com/antidev/be/exception/GlobalExceptionHandler.java
BE/src/main/java/com/antidev/be/security/**
```

Then summarize:

- How to get current authenticated user.
- Whether admin role is `ADMIN`, `ROLE_ADMIN`, or another value.
- Whether API prefix `/api/v1` is already configured globally.
- Whether `Category` already exists.

If unclear, ask.

## Step 1 — Enums/constants

Add Community enums without changing existing auth constants:

```text
PostStatus
CommentStatus
EmoteType
```

Location should follow existing project convention, likely:

```text
BE/src/main/java/com/antidev/be/constant
```

## Step 2 — Entities

Add:

```text
Post.java
Comment.java
PostEmote.java
SavedPost.java
SavedPostFolder.java
Category.java
```

Use existing `BaseEntity` if compatible.

Use UUID IDs because existing `User.userId` is UUID.

Do not add reverse mapping to `User`.

Recommended constraints:

```text
post_emotes: unique(post_id, user_id)
saved_posts: unique(post_id, user_id)
saved_post_folders: unique(user_id, name)
categories: unique(name)
```

## Step 3 — Repositories

Add repositories in:

```text
BE/src/main/java/com/antidev/be/repository
```

Required query capabilities:

- Published posts with pagination.
- Search post by title/content.
- Filter post by category.
- Filter post by author.
- Get root comments by post.
- Get replies by parent comment.
- Count comments by post.
- Count emotes grouped by type.
- Check existing emote by user and post.
- Check existing saved post by user and post.
- Get folders by user.

## Step 4 — DTOs

Add request DTOs under the existing DTO request package.

Add response DTOs under the existing DTO response package.

Use Jakarta Validation:

```text
@NotBlank
@Size
@NotNull
```

Respect config length values if already available.

## Step 5 — Error codes

Extend existing `ErrorCode.java` only. Do not rewrite it.

Add:

```text
POST_NOT_FOUND(4001, "Post not found", HttpStatus.NOT_FOUND)
COMMENT_NOT_FOUND(4002, "Comment not found", HttpStatus.NOT_FOUND)
CATEGORY_NOT_FOUND(4003, "Category not found", HttpStatus.NOT_FOUND)
CATEGORY_ALREADY_EXISTS(4004, "Category already exists", HttpStatus.BAD_REQUEST)
FOLDER_NOT_FOUND(4005, "Folder not found", HttpStatus.NOT_FOUND)
SAVED_POST_NOT_FOUND(4006, "Saved post not found", HttpStatus.NOT_FOUND)
ALREADY_SAVED(4007, "Post already saved", HttpStatus.BAD_REQUEST)
INVALID_REQUEST(4008, "Invalid request", HttpStatus.BAD_REQUEST)
POST_ACCESS_DENIED(4009, "You cannot modify this post", HttpStatus.FORBIDDEN)
COMMENT_ACCESS_DENIED(4010, "You cannot modify this comment", HttpStatus.FORBIDDEN)
```

Use existing enum format exactly.

## Step 6 — Services

Create service interfaces and implementation classes.

Business rules must stay in serviceImpl, not controller.

Key methods:

```text
PostService:
- createPost
- getPostById
- getAllPublishedPosts
- searchPosts
- getPostsByCategory
- getUserPosts
- updatePost
- deletePost
- hidePost
- deletePostByAdmin

CommentService:
- createComment
- getCommentsByPost
- updateComment
- deleteComment
- hideComment
- deleteCommentByAdmin

PostEmoteService:
- addEmote
- removeEmote
- getEmoteSummary

SavedPostService:
- savePost
- unsavePost
- isPostSaved
- getSavedPostsByFolder
- getSavedPostsWithoutFolder

SavedPostFolderService:
- createFolder
- getUserFolders
- getFolderById
- updateFolder
- deleteFolder

CategoryService:
- createCategory
- getAllCategories
- getCategoryById
- updateCategory
- deleteCategory
```

## Step 7 — Controllers

Add controllers only for community endpoints.

Controller should:

- Get current user by existing security convention.
- Validate request body.
- Call service.
- Wrap response using `ApiResponse`.

Controller should not:

- Query repositories directly.
- Contain ownership checks.
- Build nested comment tree manually if service handles it.

## Step 8 — Config

Add community config in `application.yaml` only if needed:

```yaml
community:
  post:
    max-length: 5000
    title-max-length: 255
    requires-approval: false
  comment:
    max-length: 2000
    max-depth: 10
  daily-post-reward:
    enabled: false
    coin-amount: 10
    limit-per-day: 1
  emotes:
    types: [LIKE, LOVE, HAHA, WOW, SAD, ANGRY]
```

For now, set daily reward `enabled: false` unless Wallet module already exists.

## Step 9 — Tests

Add tests without deleting old tests.

Minimum:

- PostService create/update/delete owner check.
- CommentService parent comment same-post validation.
- PostEmoteService unique emote update behavior.
- SavedPostService duplicate save handling.
- CategoryService duplicate category handling.

## Step 10 — Verify no auth regression

After code:

```bash
cd BE
./mvnw test
```

Also check git diff does not include protected auth files unless explicitly approved.
