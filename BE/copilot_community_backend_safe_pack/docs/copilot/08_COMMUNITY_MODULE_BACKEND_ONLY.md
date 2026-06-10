# 08 — Community Module Backend-Only Extract

This file extracts only the Backend-relevant parts from `COMMUNITY_MODULE.md`.

## Backend paths

Use current project paths:

```text
BE/src/main/java/com/antidev/be/entity
BE/src/main/java/com/antidev/be/repository
BE/src/main/java/com/antidev/be/service
BE/src/main/java/com/antidev/be/serviceImpl
BE/src/main/java/com/antidev/be/controller
BE/src/main/java/com/antidev/be/dto
BE/src/main/java/com/antidev/be/exception
```

## Entities

### Post

Fields:

```text
postId
author
title
content
status
category
comments
emotes
savedPosts
```

Statuses:

```text
DRAFT, PUBLISHED, PENDING_APPROVAL, HIDDEN, DELETED, REPORTED
```

### Comment

Fields:

```text
commentId
post
user
parentComment
content
status
replies
```

Supports nested tree structure.

### PostEmote

Fields:

```text
emoteId
post
user
emoteType
```

Rule:

```text
one emote per user per post
```

Emote types:

```text
LIKE, LOVE, HAHA, WOW, SAD, ANGRY
```

### SavedPost

Fields:

```text
savedPostId
user
post
folder
```

Rule:

```text
one save per user per post
```

### SavedPostFolder

Fields:

```text
folderId
user
name
savedPosts
```

### Category

Fields:

```text
categoryId
name
description
posts
```

## Services

```text
PostService/PostServiceImpl
CommentService/CommentServiceImpl
PostEmoteService/PostEmoteServiceImpl
SavedPostService/SavedPostServiceImpl
SavedPostFolderService/SavedPostFolderServiceImpl
CategoryService/CategoryServiceImpl
```

## Controllers

```text
PostController
CommentController
PostInteractionController
SavedPostFolderController
CategoryController
```

## Error codes

Add to existing `ErrorCode.java`:

```text
POST_NOT_FOUND (4001)
COMMENT_NOT_FOUND (4002)
CATEGORY_NOT_FOUND (4003)
CATEGORY_ALREADY_EXISTS (4004)
FOLDER_NOT_FOUND (4005)
SAVED_POST_NOT_FOUND (4006)
ALREADY_SAVED (4007)
INVALID_REQUEST (4008)
```

Additional safe error codes:

```text
POST_ACCESS_DENIED (4009)
COMMENT_ACCESS_DENIED (4010)
FOLDER_ACCESS_DENIED (4011)
```

## Config

Add to `application.yaml` only if needed:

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

Wallet reward is intentionally disabled now because Wallet module is not part of this task.
