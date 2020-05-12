import React, {FC} from 'react';
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import {RouteComponentProps, withRouter} from "react-router";
import {connect} from "react-redux";
import './Homepage.css'

interface IProps extends RouteComponentProps<any>, StoreProps {
}

const Homepage: FC<IProps> = (props) => {
    return (
        <div></div>
    );
}

export default connect(stateToProps, dispatchToProps)(withRouter(Homepage))
