import React, {FC} from 'react';
import {IdiomProps, idiomToProps} from "../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";

interface IProps extends RouteComponentProps<any>, IdiomProps {

}

const ForgotPassword : FC<IProps> = () => {
    return (
        <div>

        </div>
    );
}

export default connect(idiomToProps)(ForgotPassword);
  