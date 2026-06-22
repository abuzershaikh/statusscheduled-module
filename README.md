# WhatsApp Status Scheduler Module

Android module for scheduling and managing WhatsApp status updates with batch processing capabilities.

## Features

- Schedule WhatsApp status updates with custom timing
- Batch processing of multiple status updates
- Media picker integration for images and videos
- Automated status posting service
- Database persistence with Room
- Alarm-based scheduling system

## Structure

```
statusscheduled/
├── database/
│   ├── StatusBatchDao.kt          # Database access object
│   └── StatusBatchRepository.kt   # Repository pattern implementation
├── models/
│   └── StatusBatchModels.kt       # Data models
├── screens/
│   ├── MediaPickerScreen.kt       # Media selection UI
│   ├── ScheduleSettingsScreen.kt  # Scheduling configuration
│   ├── StatusBatchListScreen.kt   # Batch list view
│   ├── StatusBatchPreviewScreen.kt # Status preview
│   └── StatusSchedulerGuide.kt    # User guide
├── StatusAutoScheduledActivity.kt    # Main activity
├── StatusAutoScheduledState.kt       # State management
├── StatusBatchAlarmReceiver.kt       # Alarm receiver
├── StatusBatchExecutionService.kt    # Execution service
├── StatusBatchManager.kt             # Batch manager
├── StatusBatchPostingService.kt      # Posting service
├── StatusBatchRescheduleReceiver.kt  # Reschedule handler
└── StatusSchedulerActivity.kt        # Scheduler activity
```

## Technologies

- Kotlin
- Jetpack Compose
- Room Database
- Android AlarmManager
- WorkManager
- Coroutines

## License

[Add your license here]
