import React, {FC, useEffect, useState} from 'react';
import {RouteComponentProps} from "react-router";
import {feedbackToProps, StateProps, stateToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {Report} from "../../../http/httpTypes";

interface IProps extends RouteComponentProps<any>, StateProps {

}

const GetReport: FC<IProps> = (props) => {

    const id = props.match.params.id
    const [report, setReport] = useState<Report>()

    useEffect(() => {

    }, [props.token])

    return (
        <div>
            GetReport
        </div>
    )
}

export default connect(stateToProps, feedbackToProps)(GetReport)
  