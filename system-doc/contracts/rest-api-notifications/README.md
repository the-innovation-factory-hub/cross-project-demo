# Contract: rest-api-notifications

| Field | Value |
|---|---|
| **Owner** | `notification-api` |
| **Consumers** | `notification-client` |
| **Type** | REST (synchronous) |
| **Version** | 1.2.0 |
| **Status** | Active |
| **Spec file** | [openapi.yaml](openapi.yaml) |

## Description

REST API for managing notifications and user notification preferences in NovaCRM. All endpoints are prefixed with `/api/v1/`.

## Endpoints

| Method | Path | Description |
|---|---|---|
| GET | `/api/v1/notifications?userId={id}` | List notifications for a user |
| POST | `/api/v1/notifications` | Create a notification |
| PUT | `/api/v1/notifications/{id}/read` | Mark a notification as read |
| GET | `/api/v1/users/{userId}/preferences` | Get user notification preferences |
| PUT | `/api/v1/users/{userId}/preferences` | Update user notification preferences |

## Changelog

| Version | Date | Description |
|---|---|---|
| 1.2.0 | 2026-03-31 | Add required `content` field (String, max 255 chars) to Notification and CreateNotificationRequest. |
| 1.1.0 | 2026-03-30 | Add Priority enum (HIGH, LOW) to Notification and CreateNotificationRequest. Priority defaults to LOW when omitted. |
| 1.0.0 | 2026-03-30 | Initial contract — notifications CRUD + preferences management |
