import React, {FC} from 'react';
import {RouteComponentProps, withRouter} from "react-router";
import {dispatchToProps, idiomToProps, StoreProps} from "../../store/appStore";
import {connect} from "react-redux";

interface IProps extends RouteComponentProps<any>, StoreProps {

}

const NotFound : FC<IProps> = (props) => {
  return (
    <div>
      NotFound
    </div>
  );
}

export default connect(idiomToProps, dispatchToProps)(withRouter(NotFound))
  