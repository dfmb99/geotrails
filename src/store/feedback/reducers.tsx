import {AutoSnackbarProps} from "../../utils/AutoSnackbar";
import {Feedback, RESET_FEEDBACK, SET_FEEDBACK, SetFeedbackType} from "./types";

const start : Feedback = {isOpen: false, message: '', type: 'success'}

export default function feedbackReducer(state = start, action: SetFeedbackType): Feedback {
    if(action.type === SET_FEEDBACK) {
        state = {
            ...state,
            ...action.data
        }
    }
    if(action.type === RESET_FEEDBACK) {
        state = start
    }
    return state
}