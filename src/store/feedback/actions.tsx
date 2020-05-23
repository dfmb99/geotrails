import {Feedback, SET_FEEDBACK, SetFeedbackType} from "./types";

export function setFeedback(newFeedback: Feedback): SetFeedbackType {
    return {
        type: SET_FEEDBACK,
        data: newFeedback
    }
}