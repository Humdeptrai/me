# Community Module (Social Media) Implementation Guide

## Overview
This document describes the complete implementation of the Community/Social Media module for the Peer-to-Peer Skill Exchange Platform.

## Project Structure

### Backend (Java/Spring Boot)

#### Entities
Located in `BE/src/main/java/com/antidev/be/entity/`

1. **Post.java** - Main post entity
   - Fields: postId, author, title, content, status, category, comments, emotes, savedPosts
   - Status: DRAFT, PUBLISHED, PENDING_APPROVAL, HIDDEN, DELETED, REPORTED

2. **Comment.java** - Comment with nested structure
   - Fields: commentId, post, user, parentComment, content, status, replies
   - Supports tree-like comment structure

3. **PostEmote.java** - User reactions to posts
   - Fields: emoteId, post, user, emoteType
   - Unique constraint: one emote per user per post
   - Emote types: LIKE, LOVE, HAHA, WOW, SAD, ANGRY

4. **SavedPost.java** - Saved posts for later reading
   - Fields: savedPostId, user, post, folder
   - Unique constraint: one save per user per post

5. **SavedPostFolder.java** - User's custom folders for organizing saved posts
   - Fields: folderId, user, name, savedPosts

6. **Category.java** - Post categories
   - Fields: categoryId, name, description, posts

#### Repositories
Located in `BE/src/main/java/com/antidev/be/repository/`

- **PostRepository** - Query posts by status, category, author, with search
- **CommentRepository** - Query comments with tree structure support
- **PostEmoteRepository** - Query emotes with counting and grouping
- **SavedPostRepository** - Query saved posts by user and folder
- **SavedPostFolderRepository** - Query folders by user
- **CategoryRepository** - Query categories by name

#### Services
Located in `BE/src/main/java/com/antidev/be/service/` and `serviceImpl/`

1. **PostService/PostServiceImpl**
   - createPost, getPostById, getAllPublishedPosts
   - searchPosts, getPostsByCategory, getUserPosts
   - updatePost, deletePost, hidePost, deletePostByAdmin

2. **CommentService/CommentServiceImpl**
   - createComment (with parent support), getCommentsByPost
   - updateComment, deleteComment, hideComment, deleteCommentByAdmin

3. **PostEmoteService/PostEmoteServiceImpl**
   - addEmote (create or update), removeEmote
   - getEmoteSummary (count by type + user's current emote)

4. **SavedPostService/SavedPostServiceImpl**
   - savePost, unsavePost, isPostSaved
   - getSavedPostsByFolder, getSavedPostsWithoutFolder

5. **SavedPostFolderService/SavedPostFolderServiceImpl**
   - createFolder, getUserFolders, getFolderById
   - updateFolder, deleteFolder

6. **CategoryService/CategoryServiceImpl**
   - createCategory, getAllCategories, getCategoryById
   - updateCategory, deleteCategory

#### Controllers
Located in `BE/src/main/java/com/antidev/be/controller/`

1. **PostController** - `/api/v1/posts`
   - POST /posts - Create post
   - GET /posts - Get all published posts (paginated)
   - GET /posts/{postId} - Get single post
   - GET /posts/search - Search posts
   - GET /posts/category/{categoryId} - Posts by category
   - GET /posts/user/{userId} - User's posts
   - PATCH /posts/{postId} - Update post
   - DELETE /posts/{postId} - Delete post

2. **CommentController** - `/api/v1/posts/{postId}/comments`
   - POST /posts/{postId}/comments - Create comment
   - GET /posts/{postId}/comments - Get all comments (nested)
   - PATCH /posts/comments/{commentId} - Update comment
   - DELETE /posts/comments/{commentId} - Delete comment

3. **PostInteractionController** - `/api/v1/posts`
   - POST /posts/{postId}/emotes - Add emote
   - DELETE /posts/{postId}/emotes - Remove emote
   - POST /posts/{postId}/save - Save post
   - DELETE /posts/{postId}/save - Unsave post

4. **SavedPostFolderController** - `/api/v1/saved-post-folders`
   - POST /saved-post-folders - Create folder
   - GET /saved-post-folders - List user's folders
   - GET /saved-post-folders/{folderId} - Get folder details
   - PATCH /saved-post-folders/{folderId} - Update folder
   - DELETE /saved-post-folders/{folderId} - Delete folder
   - GET /saved-post-folders/{folderId}/posts - Get posts in folder

5. **CategoryController** - `/api/v1/categories`
   - POST /categories - Create category (admin)
   - GET /categories - Get all categories
   - GET /categories/{categoryId} - Get category details
   - PATCH /categories/{categoryId} - Update category (admin)
   - DELETE /categories/{categoryId} - Delete category (admin)

#### DTOs
Located in `BE/src/main/java/com/antidev/be/dto/`

**Request DTOs:**
- CreatePostRequest - content, title, categoryId
- UpdatePostRequest - content, title, categoryId
- CreateCommentRequest - content, parentCommentId
- AddEmoteRequest - emoteType
- CreateSavedPostFolderRequest - name

**Response DTOs:**
- PostResponse - Complete post data with author, category, emotes summary, comment count, save count
- CommentResponse - Comment with nested replies
- SavedPostFolderResponse - Folder with post count

#### Error Codes
Added to `ErrorCode.java`:
- POST_NOT_FOUND (4001)
- COMMENT_NOT_FOUND (4002)
- CATEGORY_NOT_FOUND (4003)
- CATEGORY_ALREADY_EXISTS (4004)
- FOLDER_NOT_FOUND (4005)
- SAVED_POST_NOT_FOUND (4006)
- ALREADY_SAVED (4007)
- INVALID_REQUEST (4008)

### Frontend (React/TypeScript)

#### Types
Located in `FE/src/services/communityTypes.ts`

```typescript
type EmoteType = 'LIKE' | 'LOVE' | 'HAHA' | 'WOW' | 'SAD' | 'ANGRY'
type PostStatus = 'DRAFT' | 'PUBLISHED' | 'PENDING_APPROVAL' | 'HIDDEN' | 'DELETED' | 'REPORTED'
type CommentStatus = 'ACTIVE' | 'HIDDEN' | 'DELETED' | 'REPORTED'

interface Post { ... }
interface Comment { ... }
interface SavedPostFolder { ... }
interface Category { ... }
```

#### API Service
Located in `FE/src/services/communityService.ts`

Exports API functions:
- **postService** - Create, get, search, update, delete posts
- **commentService** - Create, get, update, delete comments
- **emoteService** - Add/remove emotes
- **savedPostService** - Save/unsave posts
- **folderService** - Manage saved post folders
- **categoryService** - Manage categories

#### Components
Located in `FE/src/components/Community/`

1. **CommunityFeed.tsx**
   - Main feed component showing all posts
   - Search functionality
   - Pagination with "Load More"
   - Post creation form

2. **PostCard.tsx**
   - Displays individual post
   - Like button with count
   - Comment section with nested structure
   - Save button
   - User info and timestamps

3. **PostCreate.tsx**
   - Form to create new posts
   - Title (optional), content, category selection
   - Validation and error handling
   - Loading state

#### Styles
CSS files with responsive design:
- **PostCard.css** - Post card styling, comments section
- **PostCreate.css** - Form styling
- **CommunityFeed.css** - Feed layout, search bar, pagination

## API Endpoints Summary

### Posts
```
POST   /api/v1/posts
GET    /api/v1/posts
GET    /api/v1/posts/{postId}
GET    /api/v1/posts/search?keyword=...
GET    /api/v1/posts/category/{categoryId}
GET    /api/v1/posts/user/{userId}
PATCH  /api/v1/posts/{postId}
DELETE /api/v1/posts/{postId}
```

### Comments
```
POST   /api/v1/posts/{postId}/comments
GET    /api/v1/posts/{postId}/comments
PATCH  /api/v1/posts/comments/{commentId}
DELETE /api/v1/posts/comments/{commentId}
```

### Emotes & Save
```
POST   /api/v1/posts/{postId}/emotes
DELETE /api/v1/posts/{postId}/emotes
POST   /api/v1/posts/{postId}/save
DELETE /api/v1/posts/{postId}/save
```

### Saved Post Folders
```
POST   /api/v1/saved-post-folders
GET    /api/v1/saved-post-folders
GET    /api/v1/saved-post-folders/{folderId}
PATCH  /api/v1/saved-post-folders/{folderId}
DELETE /api/v1/saved-post-folders/{folderId}
GET    /api/v1/saved-post-folders/{folderId}/posts
```

### Categories
```
POST   /api/v1/categories
GET    /api/v1/categories
GET    /api/v1/categories/{categoryId}
PATCH  /api/v1/categories/{categoryId}
DELETE /api/v1/categories/{categoryId}
```

## Key Features

### Nested Comments
- Comments support parent-child relationships
- Tree structure visualization on frontend
- Recursive loading of replies

### Emote System
- 6 predefined emote types
- One emote per user per post
- Real-time emote count updates
- Emote summary in response

### Saved Posts
- Users can organize saved posts into custom folders
- Default folder (without folder assignment)
- Move posts between folders
- Track save count per post

### Search & Filter
- Full-text search on post content and title
- Filter by category
- Filter by author (user's posts)
- Paginated results

### Status Management
- Posts can be drafted, published, or pending approval
- Admin can hide/delete posts
- Comments can be hidden or deleted

## Integration Points

### With Existing System
1. **User Integration**
   - Posts and comments linked to User entity
   - User authorization for create/update/delete operations

2. **Wallet Integration** (Future)
   - First valid post per day rewards coin
   - Admin may receive coin from moderation actions

3. **Notification Integration** (Future)
   - Notify on new comment
   - Notify on post like/save
   - Notify on reply to comment

4. **Report System Integration** (Future)
   - Report posts/comments
   - Admin review and action
   - Track report history

## Configuration

All configurable values should be placed in `application.yaml`:

```yaml
community:
  post:
    maxLength: 5000
    titleMaxLength: 255
    requiresApproval: false
  comment:
    maxLength: 2000
    maxDepth: 10
  daily-post-reward:
    enabled: true
    coinAmount: 10
    limitPerDay: 1
  emotes:
    types: [LIKE, LOVE, HAHA, WOW, SAD, ANGRY]
```

## Testing Recommendations

### Backend Unit Tests
- PostService: CRUD operations, search, filtering
- CommentService: Nested comments, authorization
- PostEmoteService: Emote uniqueness, summary calculation
- SavedPostService: Save/unsave, folder management

### Backend Integration Tests
- PostController: API responses, pagination
- CommentController: Nested structure responses
- PostInteractionController: Emote and save endpoints

### Frontend Component Tests
- CommunityFeed: Loading, pagination, search
- PostCard: Like, comment, save interactions
- PostCreate: Form validation, submission

## Future Enhancements

1. **Rich Text Editor** - Format text, add images, links
2. **Hashtags** - Tag posts with hashtags, search by tags
3. **Trending** - Show trending posts based on engagement
4. **User Mentions** - Mention users in posts/comments, notifications
5. **Moderation** - Advanced content filtering, auto-flagging
6. **Analytics** - Track post performance, user engagement
7. **Infinite Scroll** - Replace pagination with infinite scroll
8. **Real-time Updates** - WebSocket for live post/comment updates

## Deployment Checklist

- [ ] Database migrations applied
- [ ] Entities and repositories created
- [ ] Services implemented and tested
- [ ] Controllers mapped and tested
- [ ] Frontend components created
- [ ] API endpoints verified
- [ ] Error handling configured
- [ ] CORS configured for frontend
- [ ] Pagination tested
- [ ] Search functionality tested
- [ ] Authorization/permissions verified
- [ ] Performance optimization (lazy loading, caching)
