import {AutoSnackbarProps} from "../../utils/AutoSnackbar";

export const SET_FEEDBACK = "SET_FEEDBACK"
export const RESET_FEEDBACK = "RESET_FEEDBACK"

export interface Feedback {
    type: 'warning' | 'success' | 'error' | 'info'
    message: string
    isOpen: boolean
}

interface SetFeedbackAction {
    type: typeof SET_FEEDBACK
    data: Feedback
}

interface ResetFeedbackAction {
    type: typeof RESET_FEEDBACK
}

export type SetFeedbackType = SetFeedbackAction | ResetFeedbackAction