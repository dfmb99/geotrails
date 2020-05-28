import React, {FC, useEffect, useState} from 'react';
import {StateProps, stateToProps} from "../../../../store/appStore";
import {connect} from "react-redux";
import {stats} from "../../../../http/http";

interface IProps extends StateProps {
    selected: boolean
}

const Graphs: FC<IProps> = (props: IProps) => {

    const [data, setData] = useState()

    useEffect(() => {
        if (props.token !== '' && props.selected) {
            console.log(props.token)
            console.log(Date.now()- 86400000)
            stats(props.token, "GAE_INST", 'pt', Date.now() - 86400000).then(
                res => {
                    setData(res.data)
                    console.log(res)
                }
            )
        }
    }, [props.token, props.selected])

    return (
        <div>
            Graphs
        </div>
    );
}

export default connect(stateToProps)(Graphs);
  