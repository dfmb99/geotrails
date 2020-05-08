import React, {FC} from 'react';
import {RouteComponentProps} from "react-router";
import {StoreProps} from "../../store/appStore";

interface IProps extends RouteComponentProps<any>, StoreProps {

}

const ConfirmEmail: FC<IProps> = (props) => {

    const name: string = props.match.params.id

    return (
        <div>
            {props.idiom.confirm}
        </div>
    );
}

export default ConfirmEmail;
  