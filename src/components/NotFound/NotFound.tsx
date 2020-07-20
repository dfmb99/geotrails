import React, {FC} from 'react';
import {RouteComponentProps, withRouter} from "react-router";
import {dispatchToProps, idiomToProps, StoreProps} from "../../store/appStore";
import {connect} from "react-redux";
import './NotFound.css'

interface IProps extends RouteComponentProps<any>, StoreProps {

}

const NotFound: FC<IProps> = (props) => {

    return (
        <div className="wrapper-nomatch">
            <p className='warning-wrapper'>404 Not Found</p>

            <p className='warning-wrapper' style={{marginTop: '10vh'}}
               onClick={() => props.history.push('/')}>{props.idiom.notFound}</p>
        </div>
    )
}

export default connect(idiomToProps, dispatchToProps)(withRouter(NotFound))
  