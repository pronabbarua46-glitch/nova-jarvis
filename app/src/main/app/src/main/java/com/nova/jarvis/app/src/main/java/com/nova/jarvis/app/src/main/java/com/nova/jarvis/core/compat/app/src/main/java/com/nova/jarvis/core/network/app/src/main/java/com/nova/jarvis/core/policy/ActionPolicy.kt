package com.nova.jarvis.core.policy

/**
 * Safety rules for every action NOVA can take.
 * SAFE: runs directly.
 * NEEDS_CONFIRMATION: the user must tap Confirm first.
 * EXPLICIT_APPROVAL_ONLY: calls, messages and payments. These are never run automatically.
 */
enum class ActionRisk { SAFE, NEEDS_CONFIRMATION, EXPLICIT_APPROVAL_ONLY }

sealed interface AssistantAction {
    data object CreateTask : AssistantAction
    data object CreateNote : AssistantAction
    data object ReadTasks : AssistantAction
    data object DeleteItem : AssistantAction
    data object SetReminder : AssistantAction
    data object PlaceCall : AssistantAction
    data object SendMessage : AssistantAction
    data object MakePayment : AssistantAction
}

object ActionPolicy {
    fun riskOf(action: AssistantAction): ActionRisk = when (action) {
        AssistantAction.CreateTask,
        AssistantAction.CreateNote,
        AssistantAction.ReadTasks -> ActionRisk.SAFE

        AssistantAction.DeleteItem,
        AssistantAction.SetReminder -> ActionRisk.NEEDS_CONFIRMATION

        AssistantAction.PlaceCall,
        AssistantAction.SendMessage,
        AssistantAction.MakePayment -> ActionRisk.EXPLICIT_APPROVAL_ONLY
    }
}
