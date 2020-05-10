import React, {FC, useEffect, useState} from 'react';
import {connect} from "react-redux";
import {dispatchToProps, IdiomProps, idiomToProps, stateToProps, StoreProps} from "../../store/appStore";
import {RouteComponentProps, withRouter} from "react-router";
import "./Backoffice.css"
import {getUser} from "../../http/http";


interface IProps extends RouteComponentProps<any>, StoreProps {

}


const Backoffice : FC<IProps> = (props) => {

    const [role, setRole] = useState(0)

    useEffect(() => {
        if (props.token !== '')
            getUser(props.token, props.user, props.idiom.idiom).then(
                response => {
                    setRole(response.data.role)
                },
                err => {

                }
            )
    }, [props.token, props.user])

    return (
    <div>
      Backoffice {props.user}
    </div>
  );
}

export default connect(stateToProps, dispatchToProps)(withRouter(Backoffice));
