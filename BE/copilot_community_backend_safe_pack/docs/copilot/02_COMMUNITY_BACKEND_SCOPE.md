# 02 — Community Backend Scope

Source specification: `COMMUNITY_MODULE.md`.

## Implement Backend only

Implement the Backend part under:

```text
BE/src/main/java/com/antidev/be
```

Do not implement anything under:

```text
FE/
```

## Required Community entities

Create these if not already present:

| Entity | Purpose |
|---|---|
| `Post` | Main community post |
| `Comment` | Nested comment tree |
| `PostEmote` | User reaction to post |
| `SavedPost` | User saved post |
| `SavedPostFolder` | User folder for saved posts |
| `Category` | Post category, only if no compatible category exists |

## Required repositories

```text
PostRepository
CommentRepository
PostEmoteRepository
SavedPostRepository
SavedPostFolderRepository
CategoryRepository
```

## Required services

Interfaces:

```text
PostService
CommentService
PostEmoteService
SavedPostService
SavedPostFolderService
CategoryService
```

Implementations:

```text
PostServiceImpl
CommentServiceImpl
PostEmoteServiceImpl
SavedPostServiceImpl
SavedPostFolderServiceImpl
CategoryServiceImpl
```

Follow current project style: interfaces in `service`, implementations in `serviceImpl`.

## Required controllers

```text
PostController
CommentController
PostInteractionController
SavedPostFolderController
CategoryController
```

## Required DTOs

Request DTOs:

```text
CreatePostRequest
UpdatePostRequest
CreateCommentRequest
AddEmoteRequest
CreateSavedPostFolderRequest
UpdateSavedPostFolderRequest
CreateCategoryRequest
UpdateCategoryRequest
```

Response DTOs:

```text
PostResponse
CommentResponse
EmoteSummaryResponse
SavedPostFolderResponse
CategoryResponse
```

## Explicitly out of scope now

Do not implement:

- Frontend service/types/components.
- CSS.
- WebSocket realtime post updates.
- AI moderation.
- Rich text editor.
- Hashtags.
- Trending feed.
- User mentions.
- Analytics.

## Integration points to keep safe

Community uses existing `User` entity for:

- Post author.
- Comment user.
- Emote user.
- Saved post owner.
- Folder owner.

Do not change `User` fields.
