import React from 'react';
import {IdiomProps, idiomToProps} from "../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";

interface IProps extends RouteComponentProps<any>, IdiomProps {

}

const ForgotPassword = () => {
  return (
    <div>
      ForgotPassword
    </div>
  );
}

export default connect(idiomToProps)(ForgotPassword);
  