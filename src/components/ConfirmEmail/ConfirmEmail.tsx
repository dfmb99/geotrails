import React, {FC} from 'react';
import {RouteComponentProps} from "react-router";
import {IdiomProps, idiomToProps} from "../../store/appStore";
import {connect} from "react-redux";
import './ConfirmEmail.css'

interface IProps extends RouteComponentProps<any>, IdiomProps {

}

const ConfirmEmail: FC<IProps> = (props) => {

    const name: string = props.match.params.id

    return (
        <div className='confirm-wrapper'>
            {props.idiom.confirm + name + '.'}
        </div>
    );
}

export default connect(idiomToProps)(ConfirmEmail);
  