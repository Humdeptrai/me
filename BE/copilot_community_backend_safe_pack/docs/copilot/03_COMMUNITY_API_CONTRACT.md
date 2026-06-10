# 03 — Community API Contract

Use existing `ApiResponse` wrapper.

Controller methods should return `ResponseEntity<ApiResponse<?>>` or the existing project equivalent.

## Base paths

If existing project uses no `/api/v1` global prefix, use the paths exactly as below.

If a global prefix is configured elsewhere, do not duplicate it.

## Posts

```http
POST   /api/v1/posts
GET    /api/v1/posts
GET    /api/v1/posts/{postId}
GET    /api/v1/posts/search?keyword=...
GET    /api/v1/posts/category/{categoryId}
GET    /api/v1/posts/user/{userId}
PATCH  /api/v1/posts/{postId}
DELETE /api/v1/posts/{postId}
```

## Comments

```http
POST   /api/v1/posts/{postId}/comments
GET    /api/v1/posts/{postId}/comments
PATCH  /api/v1/posts/comments/{commentId}
DELETE /api/v1/posts/comments/{commentId}
```

## Emotes and saved posts

```http
POST   /api/v1/posts/{postId}/emotes
DELETE /api/v1/posts/{postId}/emotes
POST   /api/v1/posts/{postId}/save
DELETE /api/v1/posts/{postId}/save
```

## Saved post folders

```http
POST   /api/v1/saved-post-folders
GET    /api/v1/saved-post-folders
GET    /api/v1/saved-post-folders/{folderId}
PATCH  /api/v1/saved-post-folders/{folderId}
DELETE /api/v1/saved-post-folders/{folderId}
GET    /api/v1/saved-post-folders/{folderId}/posts
```

## Categories

```http
POST   /api/v1/categories
GET    /api/v1/categories
GET    /api/v1/categories/{categoryId}
PATCH  /api/v1/categories/{categoryId}
DELETE /api/v1/categories/{categoryId}
```

## Request DTO guide

### CreatePostRequest

```json
{
  "title": "Optional title",
  "content": "Post content",
  "categoryId": "uuid-or-null"
}
```

### CreateCommentRequest

```json
{
  "content": "Comment content",
  "parentCommentId": "uuid-or-null"
}
```

### AddEmoteRequest

```json
{
  "emoteType": "LIKE"
}
```

### CreateSavedPostFolderRequest

```json
{
  "name": "Learning resources"
}
```

## Response DTO guide

Never expose raw JPA entity.

Post response should include:

```text
postId
owner/author basic info
category basic info
title
content
status
emote summary
comment count
save count
createdAt
updatedAt
```

Comment response should include nested replies.

## HTTP behavior

Use existing project error-handling style.

Recommended status mapping comes from `ErrorCode` existing `HttpStatusCode` field.
