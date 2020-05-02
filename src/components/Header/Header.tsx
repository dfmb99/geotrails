import React, {FC} from 'react';
import './Header.css'
import {connect} from "react-redux";
import {Button} from "@material-ui/core";
import {RouteComponentProps, withRouter} from "react-router";
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
interface IProps extends RouteComponentProps<any>, StoreProps {
}

const Header: FC<IProps> = (props) => {
  return (
      <React.Fragment>
          <header className='header-wrapper'>
            <div className='header-text'>{props.idiom.header.title}</div>
              <div className='buttons-wrapper'>
                  <Button onClick={() => props.history.push('/login')}>{props.idiom.header.login}</Button>
                  <Button onClick={() => props.history.push('/register')}>{props.idiom.header.register}</Button>
              </div>
         </header>
      </ React.Fragment >
  );
}

export default connect(stateToProps, dispatchToProps)(withRouter(Header))
